package com.example.ads

/**
 * Modular Rewarded Ad abstraction for Iranian markets
 * (Café Bazaar / Myket) – Tapsell Plus / Adivery ready.
 *
 * برای اتصال واقعی:
 * 1) SDK تپسل یا ادیوری را در app/build.gradle.kts اضافه کنید
 * 2) Zone ID را در .env بگذارید
 * 3) IranMarketAdAdapter را با TapsellPlusAdapter / AdiveryAdapter عوض کنید
 *    و isLiveSdkConnected = true قرار دهید
 */
enum class AdRewardPurpose(
    val titleFa: String,
    val rewardSummaryFa: String,
) {
    FREE_COINS("سکه رایگان هدیه", "+۶۰ سکه به کیف پول شما اضافه می‌شود"),
    SECOND_CHANCE("فرصت مجدد در مرحله", "تخته میانی پاک شده و +۱۰ حرکت اضافه می‌گیرید"),
    FREE_BOOSTER("ابزار کمکی رایگان", "۱ ابزار کمکی رایگان دریافت می‌کنید"),
    WHEEL_SPIN("چرخش اضافه گردونه شانس", "یک چرخش رایگان گردونه شانس دریافت می‌کنید"),
    REFILL_HEART("دریافت جان اضافه", "+۲ جان فوری برای ادامه ماجراجویی"),
}

interface RewardedAdAdapter {
    val providerNameFa: String
    val isLiveSdkConnected: Boolean
    fun prepareAd(purpose: AdRewardPurpose)
    /** فراخوانی نمایش تبلیغ. onRewarded وقتی کاربر جایزه گرفت صدا زده می‌شود. */
    fun showRewarded(
        purpose: AdRewardPurpose,
        onRewarded: () -> Unit,
        onFailed: (String) -> Unit = {},
        onDismissed: () -> Unit = {},
    )
}

/**
 * آداپتر پیش‌فرض امن برای قبل از اتصال SDK.
 * در حالت توسعه، بعد از ۲ ثانیه جایزه را شبیه‌سازی می‌کند تا فلو بازی تست شود.
 * برای انتشار واقعی حتماً با SDK واقعی جایگزین شود.
 */
class IranMarketAdAdapter(
    private val simulateInDebug: Boolean = true,
) : RewardedAdAdapter {
    override val providerNameFa: String =
        if (simulateInDebug) "حالت آزمایشی تبلیغ (آماده اتصال تپسل/ادیوری)"
        else "آماده اتصال به تپسل / ادیوری (کافه‌بازار و مایکت)"

    override val isLiveSdkConnected: Boolean = false

    override fun prepareAd(purpose: AdRewardPurpose) {
        // TapsellPlus.requestRewardedVideoAd(zoneId) یا Adivery.prepareRewardedAd(placementId)
    }

    override fun showRewarded(
        purpose: AdRewardPurpose,
        onRewarded: () -> Unit,
        onFailed: (String) -> Unit,
        onDismissed: () -> Unit,
    ) {
        if (simulateInDebug) {
            // شبیه‌سازی تماشای تبلیغ برای تست فلو
            onRewarded()
            onDismissed()
        } else {
            onFailed("SDK تبلیغات هنوز متصل نشده است. کلید تپسل/ادیوری را تنظیم کنید.")
        }
    }
}

/*
 * نمونه اتصال تپسل (بعد از اضافه کردن dependency):
 *
 * class TapsellPlusAdapter(private val activity: Activity, private val zoneId: String) : RewardedAdAdapter {
 *     override val providerNameFa = "تپسل"
 *     override val isLiveSdkConnected = true
 *     override fun prepareAd(purpose: AdRewardPurpose) {
 *         TapsellPlus.requestRewardedVideoAd(activity, zoneId, object : AdRequestCallback() { ... })
 *     }
 *     override fun showRewarded(...) {
 *         TapsellPlus.showRewardedVideoAd(activity, zoneId, object : AdShowListener() {
 *             override fun onAdRewarded(response: TapsellPlusAdModel?) { onRewarded() }
 *             ...
 *         })
 *     }
 * }
 */
