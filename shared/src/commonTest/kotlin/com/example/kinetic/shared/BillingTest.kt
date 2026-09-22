package com.example.kinetic.shared

import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

/** F3.4 proof: billing flow with a fake (no store SDKs). */
class BillingTest {

    private class FakeBilling(var pro: Boolean = false) : BillingService {
        val bought = mutableListOf<String>()
        var restored = 0
        override suspend fun isPro(): Boolean = pro
        override suspend fun offerings(): List<ProductOffer> =
            listOf(ProductOffer("monthly", "Pro Monthly", "$4.99"))
        override suspend fun purchase(packageId: String): BillingResult {
            bought.add(packageId)
            pro = true
            return BillingResult.Success
        }
        override suspend fun restore(): BillingResult {
            restored++
            return BillingResult.Success
        }
    }

    @Test
    fun purchaseAndRestore() = runTest {
        val fake = FakeBilling()
        SharedBilling.init(fake)
        try {
            assertFalse(SharedBilling.service.isPro())
            assertEquals(1, SharedBilling.service.offerings().size)
            assertEquals(BillingResult.Success, SharedBilling.service.purchase("monthly"))
            assertTrue(SharedBilling.service.isPro())
            assertEquals(listOf("monthly"), fake.bought)
            assertEquals(BillingResult.Success, SharedBilling.service.restore())
            assertEquals(1, fake.restored)
        } finally {
            SharedBilling.init(JvmBillingService())
        }
    }
}
