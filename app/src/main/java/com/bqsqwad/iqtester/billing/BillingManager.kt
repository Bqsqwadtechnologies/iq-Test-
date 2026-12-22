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
import com.bqsqwad.iqtester.BuildConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Google Play Billing for the one-time "unlock result" purchase.
 * The product is a consumable in-app product (ID [BuildConfig.UNLOCK_PRODUCT_ID]) so
 * each result can be unlocked with its own small payment (for example $0.99 or $0.49).
 */
class BillingManager(context: Context) : PurchasesUpdatedListener {

    sealed interface Event {
        data object Unlocked : Event
        data class Failed(val message: String) : Event
        data object Pending : Event
        data object Cancelled : Event
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private val _price = MutableStateFlow<String?>(null)
    val price: StateFlow<String?> = _price
    private val _ready = MutableStateFlow(false)
    val ready: StateFlow<Boolean> = _ready
    private val _events = MutableSharedFlow<Event>(extraBufferCapacity = 4)
    val events: SharedFlow<Event> = _events

    private var details: ProductDetails? = null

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
            listOf(
                QueryProductDetailsParams.Product.newBuilder()
                    .setProductId(BuildConfig.UNLOCK_PRODUCT_ID)
                    .setProductType(BillingClient.ProductType.INAPP).build()
            )
        ).build()
        val res = client.queryProductDetails(params)
        details = res.productDetailsList?.firstOrNull()
        _price.value = details?.oneTimePurchaseOfferDetails?.formattedPrice
    }

    /** Consumes purchases that completed while the app was closed (e.g. pending payments). */
    private suspend fun recoverPurchases() {
        val res = client.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        )
        res.purchasesList.filter { it.purchaseState == Purchase.PurchaseState.PURCHASED }.forEach { handle(it) }
    }

    fun launch(activity: Activity): Boolean {
        val d = details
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
                if (consumed.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    _events.emit(Event.Unlocked)
                } else if (!p.isAcknowledged) {
                    client.acknowledgePurchase(AcknowledgePurchaseParams.newBuilder().setPurchaseToken(p.purchaseToken).build()) {}
                    _events.emit(Event.Unlocked)
                }
            }
            Purchase.PurchaseState.PENDING -> _events.emit(Event.Pending)
            else -> Unit
        }
    }
}
