package com.example.kinetic.shared

/**
 * F3.4: subscriptions behind an interface (RevenueCat on both OSes).
 * Mirrors app RevenueCatManager + BillingProducts ("Kinetic Pro"
 * entitlement, monthly/yearly/lifetime). Platform SDKs differ, so the
 * app/iOS entry points init the shared holder (like auth/location).
 */

const val ENTITLEMENT_KINETIC_PRO = "Kinetic Pro"

data class ProductOffer(
    val packageId: String,
    val title: String,
    val priceText: String,
)

sealed interface BillingResult {
    data object Success : BillingResult
    data object Cancelled : BillingResult
    data class Error(val message: String?) : BillingResult
}

interface BillingService {
    suspend fun isPro(): Boolean
    suspend fun offerings(): List<ProductOffer>
    suspend fun purchase(packageId: String): BillingResult
    suspend fun restore(): BillingResult
}

private object NoopBilling : BillingService {
    override suspend fun isPro(): Boolean = false
    override suspend fun offerings(): List<ProductOffer> = emptyList()
    override suspend fun purchase(packageId: String): BillingResult =
        BillingResult.Error("Billing not initialized")
    override suspend fun restore(): BillingResult =
        BillingResult.Error("Billing not initialized")
}

object SharedBilling {
    var service: BillingService = NoopBilling
        private set

    fun init(service: BillingService) {
        this.service = service
    }
}
