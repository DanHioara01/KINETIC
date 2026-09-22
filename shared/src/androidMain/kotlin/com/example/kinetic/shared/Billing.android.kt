package com.example.kinetic.shared

import android.app.Activity
import android.app.Application
import android.content.Context
import android.os.Bundle
import com.revenuecat.purchases.CustomerInfo
import com.revenuecat.purchases.Offerings
import com.revenuecat.purchases.Package
import com.revenuecat.purchases.PurchaseParams
import com.revenuecat.purchases.Purchases
import com.revenuecat.purchases.PurchasesConfiguration
import com.revenuecat.purchases.getCustomerInfoWith
import com.revenuecat.purchases.getOfferingsWith
import com.revenuecat.purchases.interfaces.UpdatedCustomerInfoListener
import com.revenuecat.purchases.purchaseWith
import com.revenuecat.purchases.restorePurchasesWith
import kotlinx.coroutines.suspendCancellableCoroutine
import java.lang.ref.WeakReference
import kotlin.coroutines.resume

class AndroidBillingService(appContext: Context) : BillingService {
    private val context = appContext.applicationContext
    private var foregroundActivity = WeakReference<Activity>(null)

    init {
        (context as? Application)?.registerActivityLifecycleCallbacks(
            object : Application.ActivityLifecycleCallbacks {
                override fun onActivityCreated(a: Activity, b: Bundle?) = Unit
                override fun onActivityStarted(a: Activity) = Unit
                override fun onActivityResumed(activity: Activity) {
                    foregroundActivity = WeakReference(activity)
                }
                override fun onActivityPaused(a: Activity) = Unit
                override fun onActivityStopped(a: Activity) = Unit
                override fun onActivitySaveInstanceState(a: Activity, b: Bundle) = Unit
                override fun onActivityDestroyed(a: Activity) = Unit
            }
        )
    }

    private suspend fun customerInfo(): CustomerInfo? =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.getCustomerInfoWith(
                onError = { cont.resume(null) },
                onSuccess = { cont.resume(it) },
            )
        }

    override suspend fun isPro(): Boolean {
        val info = customerInfo() ?: return false
        return info.entitlements[ENTITLEMENT_KINETIC_PRO]?.isActive == true
    }

    private suspend fun currentOfferings(): Offerings? =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.getOfferingsWith(
                onError = { cont.resume(null) },
                onSuccess = { cont.resume(it) },
            )
        }

    override suspend fun offerings(): List<ProductOffer> {
        val current = currentOfferings()?.current ?: return emptyList()
        return current.availablePackages.map { pkg: Package ->
            ProductOffer(
                packageId = pkg.identifier,
                title = pkg.product.title,
                priceText = pkg.product.price.formatted,
            )
        }
    }

    override suspend fun purchase(packageId: String): BillingResult {
        val activity = foregroundActivity.get()
            ?: return BillingResult.Error("No foreground activity")
        val pkg = currentOfferings()?.current?.availablePackages
            ?.firstOrNull { it.identifier == packageId }
            ?: return BillingResult.Error("Package not found: $packageId")
        return suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.purchaseWith(
                PurchaseParams.Builder(activity, pkg).build(),
                onError = { error, userCancelled ->
                    if (userCancelled) cont.resume(BillingResult.Cancelled)
                    else cont.resume(BillingResult.Error(error.message))
                },
                onSuccess = { _, _ -> cont.resume(BillingResult.Success) },
            )
        }
    }

    override suspend fun restore(): BillingResult =
        suspendCancellableCoroutine { cont ->
            Purchases.sharedInstance.restorePurchasesWith(
                onError = { cont.resume(BillingResult.Error(it.message)) },
                onSuccess = { cont.resume(BillingResult.Success) },
            )
        }
}

/** Call once from Application.onCreate (alongside the other shared inits).
 * Set [configureSdk] = false when the host app already configured RevenueCat
 * itself (calling configure twice crashes). */
private var rcConfigured = false

fun initSharedBilling(apiKey: String, configureSdk: Boolean = true) {
    if (apiKey.isBlank() || apiKey.startsWith("sk_")) return
    val ctx = checkNotNull(sharedAppContext) { "initKineticShared() must run first" }
    if (configureSdk && !rcConfigured) {
        rcConfigured = true
        Purchases.configure(PurchasesConfiguration.Builder(ctx, apiKey).build())
    }
    Purchases.sharedInstance.updatedCustomerInfoListener =
        UpdatedCustomerInfoListener { }
    SharedBilling.init(AndroidBillingService(ctx))
}
