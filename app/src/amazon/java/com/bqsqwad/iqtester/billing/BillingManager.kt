package com.bqsqwad.iqtester.billing

import android.app.Activity
import android.content.Context
import com.amazon.device.iap.PurchasingListener
import com.amazon.device.iap.PurchasingService
import com.amazon.device.iap.model.FulfillmentResult
import com.amazon.device.iap.model.ProductDataResponse
import com.amazon.device.iap.model.PurchaseResponse
import com.amazon.device.iap.model.PurchaseUpdatesResponse
import com.amazon.device.iap.model.Receipt
import com.amazon.device.iap.model.UserDataResponse
import com.bqsqwad.iqtester.data.QuestionBank
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * Amazon Appstore In-App Purchasing. Same products as Google Play: one consumable
 * SKU per test, "unlock_<testId>" (for example unlock_iq), priced at US$1.00 in the
 * Amazon Developer Console. Requires AppstoreAuthenticationKey.pem in src/amazon/assets.
 */
class BillingManager(private val context: Context) : PurchasingListener {

    sealed interface Event {
        data class Unlocked(val productId: String) : Event
        data class Failed(val message: String) : Event
        data object Pending : Event
        data object Cancelled : Event
    }

    companion object {
        fun productFor(testId: String) = "unlock_$testId"
        val allProducts: List<String> get() = QuestionBank.tests.map { productFor(it.id) }
    }

    private val _prices = MutableStateFlow<Map<String, String>>(emptyMap())
    val prices: StateFlow<Map<String, String>> = _prices
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready
    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 4)
    val events: SharedFlow<Event> = _events

    private var registered = false
    private var available = emptySet<String>()

    fun connect() {
        if (!registered) {
            runCatching { PurchasingService.registerListener(context.applicationContext, this) }
                .onSuccess { registered = true }
        }
        if (registered) {
            PurchasingService.getUserData()
            PurchasingService.getProductData(allProducts.toSet())
            PurchasingService.getPurchaseUpdates(false)
        }
    }

    fun launch(activity: Activity, productId: String): Boolean {
        if (!registered || productId !in available) {
            _events.tryEmit(Event.Failed("Amazon Appstore payments aren't available right now. Check your connection and that the app was installed from the Amazon Appstore."))
            connect(); return false
        }
        PurchasingService.purchase(productId)
        return true
    }

    override fun onUserDataResponse(response: UserDataResponse) {
        _ready.value = response.requestStatus == UserDataResponse.RequestStatus.SUCCESSFUL
    }

    override fun onProductDataResponse(response: ProductDataResponse) {
        if (response.requestStatus != ProductDataResponse.RequestStatus.SUCCESSFUL) return
        val data = response.productData.orEmpty()
        available = data.keys
        _prices.value = data.mapNotNull { (sku, p) -> p.price?.let { sku to it } }.toMap()
    }

    override fun onPurchaseResponse(response: PurchaseResponse) {
        when (response.requestStatus) {
            PurchaseResponse.RequestStatus.SUCCESSFUL -> response.receipt?.let { fulfil(it) }
            PurchaseResponse.RequestStatus.ALREADY_PURCHASED -> PurchasingService.getPurchaseUpdates(false)
            PurchaseResponse.RequestStatus.INVALID_SKU -> _events.tryEmit(Event.Failed("This unlock isn't available in your region yet."))
            PurchaseResponse.RequestStatus.PENDING -> _events.tryEmit(Event.Pending)
            else -> _events.tryEmit(Event.Cancelled)
        }
    }

    /** Delivers consumables bought while the app was closed or interrupted. */
    override fun onPurchaseUpdatesResponse(response: PurchaseUpdatesResponse) {
        if (response.requestStatus != PurchaseUpdatesResponse.RequestStatus.SUCCESSFUL) return
        response.receipts.orEmpty().forEach { fulfil(it) }
        if (response.hasMore()) PurchasingService.getPurchaseUpdates(false)
    }

    private fun fulfil(r: Receipt) {
        if (r.isCanceled) return
        _events.tryEmit(Event.Unlocked(r.sku))
        PurchasingService.notifyFulfillment(r.receiptId, FulfillmentResult.FULFILLED)
    }
}
