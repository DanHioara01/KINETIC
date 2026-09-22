package com.example.kinetic.shared

/**
 * iOS implementation via RevenueCat purchases-ios (CocoaPods).
 * STUB — Mac only, not compiled on Windows. F5 declares the pod,
 * verifies the interop names below against the installed SDK version,
 * and calls initSharedBilling() from Swift after configuring the key.
 */
class IosBillingService : BillingService {
    override suspend fun isPro(): Boolean {
        // F5: check RCPurchases.sharedPurchases() active entitlements.
        return false
    }

    override suspend fun offerings(): List<ProductOffer> = emptyList()

    override suspend fun purchase(packageId: String): BillingResult =
        BillingResult.Error("Billing not initialized on iOS yet (F5)")

    override suspend fun restore(): BillingResult =
        BillingResult.Error("Billing not initialized on iOS yet (F5)")
}

/** Call once from the Swift entry point with the RevenueCat public key. */
fun initSharedBilling(apiKey: String) {
    if (apiKey.isBlank() || apiKey.startsWith("sk_")) return
    // F5: RCPurchases.configure(withAPIKey: apiKey) then real service.
    SharedBilling.init(IosBillingService())
}
