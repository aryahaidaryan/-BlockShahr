package com.example.ads

/**
 * Modular Rewarded Ad abstraction designed for Iranian app markets
 * (Café Bazaar / Myket) and compatible with local ad networks such as
 * Tapsell Plus, Adivery, or AdMob adapters.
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
}

/**
 * Default offline-safe / pre-integration adapter.
 * Swap this implementation with TapsellPlusAdapter or AdiveryAdapter
 * once your Cafe Bazaar / Myket zone IDs are registered.
 */
class IranMarketAdAdapter : RewardedAdAdapter {
    override val providerNameFa: String = "آماده اتصال به تپسل / ادیوری (کافه‌بازار و مایکت)"
    override val isLiveSdkConnected: Boolean = false

    override fun prepareAd(purpose: AdRewardPurpose) {
        // Hook for TapsellPlus.requestRewardedVideoAd(...) / Adivery.prepareRewardedAd(...)
    }
}
