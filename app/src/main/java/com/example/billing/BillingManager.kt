package com.example.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.example.data.model.ProPlanId
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BillingUiState(
    val isPlayConnected: Boolean = false,
    val isLoading: Boolean = false,
    val hasPlayProEntitlement: Boolean = false,
    val formattedPrices: Map<ProPlanId, String> = emptyMap(),
    val statusNote: String? = null
)

/**
 * Real Google Play BillingClient (7.1.1) manager for subscriptions and one-time lifetime unlock.
 * Handles Play Store unavailability gracefully on sideload/emulator builds without faking charges.
 */
class BillingManager(context: Context) : PurchasesUpdatedListener {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences("takip_analiz_billing", Context.MODE_PRIVATE)
    private val productDetailsMap = mutableMapOf<ProPlanId, ProductDetails>()

    private val _state = MutableStateFlow(
        BillingUiState(
            hasPlayProEntitlement = prefs.getBoolean("verified_play_pro", false)
        )
    )
    val state: StateFlow<BillingUiState> = _state.asStateFlow()

    private val billingClient: BillingClient = BillingClient.newBuilder(appContext)
        .setListener(this)
        .enablePendingPurchases(
            PendingPurchasesParams.newBuilder().enableOneTimeProducts().build()
        )
        .build()

    fun connect() {
        if (billingClient.isReady) {
            queryAllProducts()
            queryExistingPurchases()
            return
        }
        _state.value = _state.value.copy(isLoading = true)
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    _state.value = _state.value.copy(
                        isPlayConnected = true,
                        isLoading = false,
                        statusNote = "Google Play Faturalandırma bağlı."
                    )
                    queryAllProducts()
                    queryExistingPurchases()
                } else {
                    _state.value = _state.value.copy(
                        isPlayConnected = false,
                        isLoading = false,
                        statusNote = "Google Play Mağaza şu an kullanılamıyor. Tüm Pro ekranlarını Önizleme Modu ile inceleyebilirsiniz."
                    )
                }
            }

            override fun onBillingServiceDisconnected() {
                _state.value = _state.value.copy(isPlayConnected = false, isLoading = false)
            }
        })
    }

    private fun queryAllProducts() {
        val subsProducts = ProPlanId.entries.filter { it.isSubscription }.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        }
        val inAppProducts = ProPlanId.entries.filter { !it.isSubscription }.map {
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(it.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        }

        if (subsProducts.isNotEmpty()) {
            val subsParams = QueryProductDetailsParams.newBuilder().setProductList(subsProducts).build()
            billingClient.queryProductDetailsAsync(subsParams) { result, list ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    val prices = _state.value.formattedPrices.toMutableMap()
                    for (pd in list) {
                        val plan = ProPlanId.entries.firstOrNull { it.productId == pd.productId } ?: continue
                        productDetailsMap[plan] = pd
                        val price = pd.subscriptionOfferDetails
                            ?.firstOrNull()
                            ?.pricingPhases
                            ?.pricingPhaseList
                            ?.lastOrNull()
                            ?.formattedPrice
                        if (!price.isNullOrBlank()) prices[plan] = price
                    }
                    _state.value = _state.value.copy(formattedPrices = prices)
                }
            }
        }

        if (inAppProducts.isNotEmpty()) {
            val inAppParams = QueryProductDetailsParams.newBuilder().setProductList(inAppProducts).build()
            billingClient.queryProductDetailsAsync(inAppParams) { result, list ->
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    val prices = _state.value.formattedPrices.toMutableMap()
                    for (pd in list) {
                        val plan = ProPlanId.entries.firstOrNull { it.productId == pd.productId } ?: continue
                        productDetailsMap[plan] = pd
                        val price = pd.oneTimePurchaseOfferDetails?.formattedPrice
                        if (!price.isNullOrBlank()) prices[plan] = price
                    }
                    _state.value = _state.value.copy(formattedPrices = prices)
                }
            }
        }
    }

    fun queryExistingPurchases(onResultMessage: ((String) -> Unit)? = null) {
        if (!billingClient.isReady) {
            onResultMessage?.invoke("Google Play Mağaza bağlantısı hazır değil.")
            return
        }
        var foundPro = false
        var remainingQueries = 2

        fun finishCheck() {
            remainingQueries -= 1
            if (remainingQueries <= 0) {
                prefs.edit().putBoolean("verified_play_pro", foundPro).apply()
                _state.value = _state.value.copy(hasPlayProEntitlement = foundPro)
                onResultMessage?.invoke(
                    if (foundPro) "Pro aboneliğiniz Google Play üzerinden doğrulandı."
                    else "Aktif bir Google Play Pro aboneliği bulunamadı."
                )
            }
        }

        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.SUBS).build()
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                if (handlePurchases(purchases)) foundPro = true
            }
            finishCheck()
        }

        billingClient.queryPurchasesAsync(
            QueryPurchasesParams.newBuilder().setProductType(BillingClient.ProductType.INAPP).build()
        ) { result, purchases ->
            if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                if (handlePurchases(purchases)) foundPro = true
            }
            finishCheck()
        }
    }

    fun launchPurchase(activity: Activity, plan: ProPlanId, onMessage: (String, Boolean) -> Unit) {
        if (!billingClient.isReady) {
            onMessage(
                "Google Play Faturalandırma bu cihazda/önizlemede aktif değil. Özellikleri denemek için Önizleme Modunu açabilirsiniz.",
                true
            )
            return
        }
        val pd = productDetailsMap[plan]
        if (pd == null) {
            onMessage(
                "${plan.productId} ürünü Play Console üzerinde henüz tanımlı değil. Test için Önizleme Modunu açabilirsiniz.",
                true
            )
            return
        }

        val productParamsBuilder = BillingFlowParams.ProductDetailsParams.newBuilder()
            .setProductDetails(pd)
        if (plan.isSubscription) {
            val offerToken = pd.subscriptionOfferDetails?.firstOrNull()?.offerToken
            if (offerToken.isNullOrBlank()) {
                onMessage("Abonelik teklif bilgisi alınamadı.", true)
                return
            }
            productParamsBuilder.setOfferToken(offerToken)
        }

        val flowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(listOf(productParamsBuilder.build()))
            .build()

        val result = billingClient.launchBillingFlow(activity, flowParams)
        if (result.responseCode != BillingClient.BillingResponseCode.OK) {
            onMessage("Satın alma akışı başlatılamadı: ${result.debugMessage}", true)
        }
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: MutableList<Purchase>?) {
        when (result.responseCode) {
            BillingClient.BillingResponseCode.OK -> {
                if (purchases != null && handlePurchases(purchases)) {
                    prefs.edit().putBoolean("verified_play_pro", true).apply()
                    _state.value = _state.value.copy(
                        hasPlayProEntitlement = true,
                        statusNote = "Teşekkürler! TakipAnaliz Pro aktif edildi."
                    )
                }
            }
            BillingClient.BillingResponseCode.USER_CANCELED -> {
                _state.value = _state.value.copy(statusNote = "Satın alma işlemi iptal edildi.")
            }
            else -> {
                _state.value = _state.value.copy(
                    statusNote = "Satın alma tamamlanamadı: ${result.debugMessage.ifBlank { "Tekrar deneyin." }}"
                )
            }
        }
    }

    private fun handlePurchases(purchases: List<Purchase>): Boolean {
        var entitled = false
        for (purchase in purchases) {
            if (purchase.purchaseState == Purchase.PurchaseState.PURCHASED) {
                val matchesPro = purchase.products.any { id ->
                    ProPlanId.entries.any { it.productId == id }
                }
                if (matchesPro) {
                    entitled = true
                    if (!purchase.isAcknowledged) {
                        val ackParams = AcknowledgePurchaseParams.newBuilder()
                            .setPurchaseToken(purchase.purchaseToken)
                            .build()
                        billingClient.acknowledgePurchase(ackParams) { }
                    }
                }
            }
        }
        return entitled
    }

    fun endConnection() {
        if (billingClient.isReady) {
            billingClient.endConnection()
        }
    }
}
