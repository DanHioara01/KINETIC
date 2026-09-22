package com.example.kinetic.shared

/** JVM (tests/devtools only): billing unavailable. */
class JvmBillingService : BillingService {
    override suspend fun isPro(): Boolean = false
    override suspend fun offerings(): List<ProductOffer> = emptyList()
    override suspend fun purchase(packageId: String): BillingResult =
        BillingResult.Error("Billing is unavailable on JVM")
    override suspend fun restore(): BillingResult =
        BillingResult.Error("Billing is unavailable on JVM")
}
