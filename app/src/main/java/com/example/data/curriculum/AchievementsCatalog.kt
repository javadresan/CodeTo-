package com.example.data.curriculum

import com.example.data.models.Achievement

object AchievementsCatalog {
    val allAchievements: List<Achievement> = listOf(
        Achievement(
            id = "first_step",
            titleFa = "اولین قدم",
            descriptionFa = "اولین درس پایتون خود را در کدتو با موفقیت به پایان رساندی.",
            categoryFa = "شروع مسیر",
            xpReward = 50,
            iconKey = "footprints",
        ),
        Achievement(
            id = "first_program",
            titleFa = "اولین برنامه",
            descriptionFa = "اولین کد پایتون را با دستور print() در محیط تمرین اجرا کردی.",
            categoryFa = "کدنویسی",
            xpReward = 50,
            iconKey = "terminal",
        ),
        Achievement(
            id = "variables_master",
            titleFa = "استاد متغیرها",
            descriptionFa = "سطح متغیرها و انواع داده (سطح ۲) را کامل کردی.",
            categoryFa = "تکمیل سطح",
            xpReward = 100,
            iconKey = "memory",
        ),
        Achievement(
            id = "loop_king",
            titleFa = "سلطان حلقه‌ها",
            descriptionFa = "سطح حلقه‌ها (for و while) را با موفقیت پشت سر گذاشتی.",
            categoryFa = "تکمیل سطح",
            xpReward = 120,
            iconKey = "loop",
        ),
        Achievement(
            id = "bug_hunter",
            titleFa = "شکارچی باگ",
            descriptionFa = "حداقل ۵ تمرین کدنویسی تعاملی را بدون خطا حل کردی.",
            categoryFa = "تمرین",
            xpReward = 100,
            iconKey = "bug",
        ),
        Achievement(
            id = "function_master",
            titleFa = "استاد توابع",
            descriptionFa = "سطح توابع (def، lambda و بازگشتی) را کامل کردی.",
            categoryFa = "تکمیل سطح",
            xpReward = 140,
            iconKey = "functions",
        ),
        Achievement(
            id = "oop_architect",
            titleFa = "معمار شی‌گرا",
            descriptionFa = "سطح برنامه‌نویسی شی‌گرا (کلاس‌ها و ارث‌بری) را به پایان رساندی.",
            categoryFa = "تکمیل سطح",
            xpReward = 160,
            iconKey = "architecture",
        ),
        Achievement(
            id = "streak_3",
            titleFa = "استمرار ۳ روزه",
            descriptionFa = "۳ روز متوالی در کدتو کدنویسی و یادگیری داشتی.",
            categoryFa = "استمرار",
            xpReward = 75,
            iconKey = "flame",
        ),
        Achievement(
            id = "streak_7",
            titleFa = "پشتکار هفتگی",
            descriptionFa = "۷ روز پیاپی بدون توقف تمرین کردی!",
            categoryFa = "استمرار",
            xpReward = 150,
            iconKey = "streak",
        ),
        Achievement(
            id = "quiz_ace",
            titleFa = "نابغه آزمون",
            descriptionFa = "در ۳ آزمون ماژول یا سطح نمره قبولی کامل گرفتی.",
            categoryFa = "آزمون",
            xpReward = 100,
            iconKey = "quiz",
        ),
        Achievement(
            id = "python_pro",
            titleFa = "پایتون‌کار حرفه‌ای",
            descriptionFa = "حداقل ۹۰ درس از دوره جامع پایتون را تکمیل کردی.",
            categoryFa = "پیشرفت",
            xpReward = 250,
            iconKey = "star",
        ),
        Achievement(
            id = "codeto_champion",
            titleFa = "قهرمان کدتو",
            descriptionFa = "هر ۱۲ سطح پایتون و پروژه‌های نهایی کدتو را فتح کردی!",
            categoryFa = "افتخار نهایی",
            xpReward = 500,
            iconKey = "trophy",
        ),
    )
}
