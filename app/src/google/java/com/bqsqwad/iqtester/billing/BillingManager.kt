package com.bqsqwad.iqtester.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ConsumeParams
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.consumePurchase
import com.android.billingclient.api.queryProductDetails
import com.android.billingclient.api.queryPurchasesAsync
import com.bqsqwad.iqtester.data.QuestionBank
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Google Play Billing. Every test has its own consumable in-app product, "unlock_<testId>"
 * (for example unlock_iq, unlock_eq), priced at US$1.00 in Play Console, so each result
 * is unlocked with its own small payment. See [productFor] and docs/PLAY_STORE.md.
 */
class BillingManager(context: Context) : PurchasesUpdatedListener {

    sealed interface Event {
        data class Unlocked(val productId: String) : Event
        data class Failed(val message: String) : Event
        data object Pending : Event
        data object Cancelled : Event
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    companion object {
        fun productFor(testId: String) = "unlock_$testId"
        val allProducts: List<String> get() = QuestionBank.tests.map { productFor(it.id) }
    }

    private val _prices = MutableStateFlow<Map<String, String>>(emptyMap())
    /** Localised price per product ID, once loaded from Google Play. */
    val prices: StateFlow<Map<String, String>> = _prices
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready
    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 4)
    val events: SharedFlow<Event> = _events

    private var details: Map<String, ProductDetails> = emptyMap()

    private val client = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases(PendingPurchasesParams.newBuilder().enableOneTimeProducts().build())
        .build()

    fun connect() {
        if (client.isReady) return
        client.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _ready.value = true
                    scope.launch { loadProduct(); recoverPurchases() }
                }
            }
            override fun onBillingServiceDisconnected() { _ready.value = false }
        })
    }

    private suspend fun loadProduct() {
        val params = QueryProductDetailsParams.newBuilder().setProductList(
            allProducts.map {
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(it)
                    .setProductType(BillingClient.ProductType.INAPP).build()
            }
        ).build()
        val res = client.queryProductDetails(params)
        details = res.productDetailsList.orEmpty().associateBy { it.productId }
        _prices.value = details.mapNotNull { (id, d) -> d.oneTimePurchaseOfferDetails?.formattedPrice?.let { id to it } }.toMap()
    }

    /** Consumes purchases that completed while the app was closed (e.g. pending payments). */
    private suspend fun recoverPurchases() {
        val res = client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        )
        res.purchasesList.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.forEach { handle(it) }
    }

    fun launch(activity: Activity, productId: String): Boolean {
        val d = details[productId]
        if (!client.isReady || d == null) {
            _events.tryEmit(Event.Failed("Google Play payments aren't available right now. Check your connection and that the app was installed from Google Play."))
            connect(); return false
        }
        val flow = BillingFlowParams.newBuilder().setProductDetailsParamsList(
            listOf(BillingFlowParams.ProductDetailsParams.newBuilder().setProductDetails(d).build())
        ).build()
        client.launchBillingFlow(activity, flow)
        return true
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> purchases?.forEach { p -> scope.launch { handle(p) } }
            BillingClient.BillingResponseCode.USER_CANCELED -> _events.tryEmit(Event.Cancelled)
            BillingClient.BillingResponseCode.ITEM_ALREADY_OWNED -> scope.launch { recoverPurchases() }
            else -> _events.tryEmit(Event.Failed(result.debugMessage.ifBlank { "Payment failed. Please try again." }))
        }
    }

    private suspend fun handle(p: Purchase) {
        when (p.purchaseState) {
            Purchase.PurchaseState.PURCHASED -> {
                val consumed = client.consumePurchase(ConsumeParams.newBuilder().setPurchaseToken(p.purchaseToken).build())
                val product = p.products.firstOrNull() ?: return
                if (consumed.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _events.emit(Event.Unlocked(product))
                } else if (!p.isAcknowledged) {
                    client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) {}
                    _events.emit(Event.Unlocked(product))
                }
            }
            Purchase.PurchaseState.PENDING -> _events.emit(Event.Pending)
            else -> Unit
        }
    }
}
