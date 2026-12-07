package com.example.domain.model

object MissionCatalog {

    // 32 Diverse Daily Missions
    val DAILY_MISSIONS: List<DailyMissionDef> = listOf(
        DailyMissionDef("m01", "معمار تازه‌کار", "۱۰ قطعه بلوک در صفحه بچین.", 10, 30, MissionCategory.PLACE_BLOCKS),
        DailyMissionDef("m02", "استاد چیدمان", "۲۵ قطعه بلوک در صفحه بچین.", 25, 55, MissionCategory.PLACE_BLOCKS),
        DailyMissionDef("m03", "معمار پرکار", "۵۰ قطعه بلوک در بازی قرار بده.", 50, 90, MissionCategory.PLACE_BLOCKS),
        DailyMissionDef("m04", "پاک‌کننده خط‌ها", "۳ ردیف یا ستون را کامل پاک کن.", 3, 35, MissionCategory.CLEAR_LINES),
        DailyMissionDef("m05", "طوفان خط‌ها", "۸ ردیف یا ستون را پاک کن.", 8, 65, MissionCategory.CLEAR_LINES),
        DailyMissionDef("m06", "شکارچی ردیف‌ها", "۱۵ ردیف یا ستون را پاک کن.", 15, 110, MissionCategory.CLEAR_LINES),
        DailyMissionDef("m07", "کمبوی طلایی", "۲ بار کمبو (حذف پیاپی یا چندتایی) بزن.", 2, 45, MissionCategory.COMBO_COUNT),
        DailyMissionDef("m08", "استاد کمبو", "۵ بار کمبو در بازی ثبت کن.", 5, 85, MissionCategory.COMBO_COUNT),
        DailyMissionDef("m09", "زنجیره بی‌وقفه", "۸ بار کمبو بزن.", 8, 130, MissionCategory.COMBO_COUNT),
        DailyMissionDef("m10", "امتیازآور", "در مجموع ۵۰۰ امتیاز کسب کن.", 500, 40, MissionCategory.SCORE_POINTS),
        DailyMissionDef("m11", "ستاره امتیاز", "در مجموع ۱٬۵۰۰ امتیاز کسب کن.", 1500, 75, MissionCategory.SCORE_POINTS),
        DailyMissionDef("m12", "سلطان رکورد", "در مجموع ۳٬۰۰۰ امتیاز کسب کن.", 3000, 120, MissionCategory.SCORE_POINTS),
        DailyMissionDef("m13", "کاشف شهر", "۱ مرحله ماجراجویی ایران را کامل کن.", 1, 50, MissionCategory.COMPLETE_STAGES),
        DailyMissionDef("m14", "جهانگرد ایرانی", "۲ مرحله ماجراجویی را کامل کن.", 2, 95, MissionCategory.COMPLETE_STAGES),
        DailyMissionDef("m15", "فاتح جاده‌ها", "۳ مرحله ماجراجویی را پشت سر بگذار.", 3, 140, MissionCategory.COMPLETE_STAGES),
        DailyMissionDef("m16", "عاشق کلاسیک", "۱ دست کامل در بخش کلاسیک بازی کن.", 1, 45, MissionCategory.PLAY_CLASSIC),
        DailyMissionDef("m17", "قهرمان کلاسیک", "۲ دست بازی کلاسیک انجام بده.", 2, 80, MissionCategory.PLAY_CLASSIC),
        DailyMissionDef("m18", "کمک‌دست هوشمند", "۱ ابزار کمکی استفاده کن.", 1, 40, MissionCategory.USE_BOOSTERS),
        DailyMissionDef("m19", "تکنیک‌دان", "۳ ابزار کمکی استفاده کن.", 3, 85, MissionCategory.USE_BOOSTERS),
        DailyMissionDef("m20", "حرف‌شناس", "۳ حرف مخفی شهرها را نمایان کن.", 3, 45, MissionCategory.DISCOVER_LETTERS),
        DailyMissionDef("m21", "رمزگشای شهرها", "۷ حرف مخفی شهرها را نمایان کن.", 7, 85, MissionCategory.DISCOVER_LETTERS),
        DailyMissionDef("m22", "گنج‌یاب کلمات", "۱۲ حرف مخفی را پیدا کن.", 12, 130, MissionCategory.DISCOVER_LETTERS),
        DailyMissionDef("m23", "چیدمان برق‌آسا", "۱۵ قطعه بلوک بچین.", 15, 40, MissionCategory.PLACE_BLOCKS),
        DailyMissionDef("m24", "مهندس سازه", "۳۵ قطعه بلوک بچین.", 35, 70, MissionCategory.PLACE_BLOCKS),
        DailyMissionDef("m25", "تمیزکار حرفه‌ای", "۵ ردیف یا ستون پاک کن.", 5, 50, MissionCategory.CLEAR_LINES),
        DailyMissionDef("m26", "انفجار رنگی", "۱۲ ردیف یا ستون پاک کن.", 12, 95, MissionCategory.CLEAR_LINES),
        DailyMissionDef("m27", "جرقه کمبو", "۳ کمبوی موفق ثبت کن.", 3, 60, MissionCategory.COMBO_COUNT),
        DailyMissionDef("m28", "رکوردشکن روز", "۲٬۰۰۰ امتیاز کسب کن.", 2000, 90, MissionCategory.SCORE_POINTS),
        DailyMissionDef("m29", "گردشگر پرانرژی", "۴ حرف مخفی آزاد کن.", 4, 55, MissionCategory.DISCOVER_LETTERS),
        DailyMissionDef("m30", "کاوشگر حرفه‌ای", "۱۰ حرف مخفی آزاد کن.", 10, 110, MissionCategory.DISCOVER_LETTERS),
        DailyMissionDef("m31", "همراه وفادار", "۲۰ قطعه بلوک در تخته قرار بده.", 20, 45, MissionCategory.PLACE_BLOCKS),
        DailyMissionDef("m32", "شاهکار امروز", "۴٬۵۰۰ امتیاز در یک روز جمع کن.", 4500, 160, MissionCategory.SCORE_POINTS),
    )

    // 15 Medals & Achievements
    val ACHIEVEMENTS: List<AchievementDef> = listOf(
        AchievementDef("ach_first_block", "اولین آجر شهر", "نخستین بلوک خود را در تخته قرار بده.", 1, 25, "star"),
        AchievementDef("ach_100_blocks", "بناهای رنگین", "۱۰۰ قطعه بلوک در بازی بچین.", 100, 60, "grid"),
        AchievementDef("ach_500_blocks", "معمار بزرگ بلوک‌شهر", "۵۰۰ قطعه بلوک بچین.", 500, 150, "castle"),
        AchievementDef("ach_first_city", "نخستین سفر", "اولین شهر ایران را کشف کن.", 1, 50, "map"),
        AchievementDef("ach_10_cities", "ایران‌گرد کنجکاو", "۱۰ مرحله ماجراجویی را کامل کن.", 10, 120, "compass"),
        AchievementDef("ach_25_cities", "سفیر شهرها", "۲۵ مرحله ماجراجویی را کامل کن.", 25, 250, "trophy"),
        AchievementDef("ach_50_cities", "فاتح ایران‌زمین", "۵۰ مرحله ماجراجویی را کامل کن.", 50, 500, "crown"),
        AchievementDef("ach_100_cities", "اسطوره صد شهر", "تمام ۱۰۰ مرحله ماجراجویی را فتح کن!", 100, 1000, "diamond"),
        AchievementDef("ach_classic_1000", "هزارتایی کلاسیک", "در بازی کلاسیک به امتیاز ۱٬۰۰۰ برس.", 1000, 75, "bolt"),
        AchievementDef("ach_classic_3000", "قهرمان کلاسیک", "در بازی کلاسیک به امتیاز ۳٬۰۰۰ برس.", 3000, 160, "flame"),
        AchievementDef("ach_classic_6000", "نابغه بی‌نهایت", "در بازی کلاسیک به امتیاز ۶٬۰۰۰ برس.", 6000, 320, "diamond"),
        AchievementDef("ach_combo_5", "طوفان کمبو", "در مجموع ۱۰ کمبوی موفق بزن.", 10, 80, "flash"),
        AchievementDef("ach_lines_50", "پاک‌ساز افسانه‌ای", "۵۰ ردیف یا ستون را پاک کن.", 50, 100, "layers"),
        AchievementDef("ach_letters_30", "واژه‌شناس کهن", "۳۰ حرف مخفی شهرها را کشف کن.", 30, 120, "book"),
        AchievementDef("ach_booster_5", "استاد ابزارها", "۵ بار از ابزارهای کمکی استفاده کن.", 5, 70, "wand"),
    )

    val LOGIN_STREAK_REWARDS: List<Pair<Int, String>> = listOf(
        40 to "۴۰ سکه هدیه",
        70 to "۷۰ سکه هدیه",
        100 to "۱۰۰ سکه + ۱ چکش",
        140 to "۱۴۰ سکه هدیه",
        180 to "۱۸۰ سکه + ۱ تعویض",
        220 to "۲۲۰ سکه + ۱ حرف",
        350 to "۳۵۰ سکه + پک طلایی!",
    )

    val WHEEL_PRIZES: List<WheelPrize> = listOf(
        WheelPrize("w1", "۴۰ سکه", coins = 40, colorHex = 0xFF00B4D8),
        WheelPrize("w2", "۱ حذف بلوک", booster = BoosterType.REMOVE_BLOCK, colorHex = 0xFFFB5607),
        WheelPrize("w3", "۸۰ سکه", coins = 80, colorHex = 0xFFFFB703),
        WheelPrize("w4", "۱ جان هدیه", hearts = 1, colorHex = 0xFFE63946),
        WheelPrize("w5", "۱۳۰ سکه", coins = 130, colorHex = 0xFF06D6A0),
        WheelPrize("w6", "۱ تعویض قطعه", booster = BoosterType.SHUFFLE_PIECES, colorHex = 0xFF8338EC),
        WheelPrize("w7", "۶۰ سکه", coins = 60, colorHex = 0xFF3A86FF),
        WheelPrize("w8", "۱ نمایش حرف", booster = BoosterType.REVEAL_LETTER, colorHex = 0xFFEC4899),
    )

    fun dailyBatchForDay(daySeed: Long): List<DailyMissionDef> {
        val start = ((daySeed * 5) % DAILY_MISSIONS.size).toInt().let {
            if (it < 0) it + DAILY_MISSIONS.size else it
        }
        return List(5) { offset ->
            DAILY_MISSIONS[(start + offset) % DAILY_MISSIONS.size]
        }
    }
}
