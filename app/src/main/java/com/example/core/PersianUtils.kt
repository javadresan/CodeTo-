package com.example.core

import java.util.Calendar

object PersianUtils {
    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')

    fun toPersianDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(persianDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun Int.toFa(): String = toPersianDigits(this.toString())

    fun Long.toFa(): String = toPersianDigits(this.toString())

    fun Float.toFaPercent(): String = "${toPersianDigits((this * 100).toInt().toString())}٪"

    fun greetingForHour(hourOfDay: Int = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)): String {
        return when (hourOfDay) {
            in 5..11 -> "صبح بخیر"
            in 12..16 -> "ظهر بخیر"
            in 17..20 -> "عصر بخیر"
            else -> "شب بخیر"
        }
    }

    fun calculateUserLevel(totalXp: Int): Int {
        return when {
            totalXp < 100 -> 1
            totalXp < 250 -> 2
            totalXp < 450 -> 3
            totalXp < 750 -> 4
            totalXp < 1100 -> 5
            totalXp < 1550 -> 6
            totalXp < 2100 -> 7
            totalXp < 2800 -> 8
            totalXp < 3600 -> 9
            totalXp < 4600 -> 10
            totalXp < 5800 -> 11
            else -> 12
        }
    }

    fun rankTitleForXp(totalXp: Int): String {
        return when {
            totalXp < 150 -> "کاوشگر کنجکاو"
            totalXp < 450 -> "کدنویس تازه‌کار"
            totalXp < 900 -> "شاگرد پایتون"
            totalXp < 1600 -> "سازنده الگوریتم"
            totalXp < 2600 -> "معمار داده"
            totalXp < 4000 -> "پایتون‌کار حرفه‌ای"
            else -> "قهرمان کدتو"
        }
    }

    fun xpRangeForLevel(level: Int): Pair<Int, Int> {
        val thresholds = listOf(0, 100, 250, 450, 750, 1100, 1550, 2100, 2800, 3600, 4600, 5800, 7500)
        val idx = (level - 1).coerceIn(0, thresholds.size - 2)
        return thresholds[idx] to thresholds[idx + 1]
    }

    fun formatPersianTimestamp(epochMillis: Long): String {
        if (epochMillis <= 0L) return "هنوز ثبت نشده"
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        val gy = cal.get(Calendar.YEAR)
        val gm = cal.get(Calendar.MONTH) + 1
        val gd = cal.get(Calendar.DAY_OF_MONTH)
        val (jy, jm, jd) = gregorianToJalali(gy, gm, gd)
        val monthNames = listOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )
        return "${jd.toFa()} ${monthNames[(jm - 1).coerceIn(0, 11)]} ${jy.toFa()}"
    }

    private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): Triple<Int, Int, Int> {
        val gdm = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
        val gy2 = if (gm > 2) gy + 1 else gy
        var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) +
            ((gy2 + 399) / 400) + gd + gdm[gm - 1]
        var jy = -1595 + (33 * (days / 12053))
        days %= 12053
        jy += 4 * (days / 1461)
        days %= 1461
        if (days > 365) {
            jy += (days - 1) / 365
            days = (days - 1) % 365
        }
        val jm: Int
        val jd: Int
        if (days < 186) {
            jm = 1 + (days / 31)
            jd = 1 + (days % 31)
        } else {
            jm = 7 + ((days - 186) / 30)
            jd = 1 + ((days - 186) % 30)
        }
        return Triple(jy, jm, jd)
    }

    val codiMotivationalQuotes = listOf(
        "هر خط کدی که می‌نویسی، یک قدم به ساختن آینده‌ات نزدیک‌تر می‌شی!",
        "اشتباه کردن در برنامه‌نویسی یعنی داری چیز جدیدی کشف می‌کنی!",
        "پایتون مثل زبان فارسی ساده و خوش‌خوانه؛ فقط روزی ۱۵ دقیقه تمرین کن!",
        "کدهای تمیز و خوانا امضای یک برنامه‌نویس حرفه‌ای هستن.",
        "اگر خطایی دیدی نترس! کُدی کنارته تا با هم باگ‌ها رو شکار کنیم.",
    )
}
