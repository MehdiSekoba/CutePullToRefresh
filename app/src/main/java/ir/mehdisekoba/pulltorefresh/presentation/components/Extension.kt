package ir.mehdisekoba.pulltorefresh.presentation.components

import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

fun String.toJalali(): String {
    return try {
        val formatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH)
        val zonedDateTime = ZonedDateTime.parse(this, formatter)

        val year = zonedDateTime.year
        val month = zonedDateTime.monthValue
        val day = zonedDateTime.dayOfMonth

        val jalali = gregorianToJalali(year, month, day)
        String.format("%04d/%02d/%02d", jalali[0], jalali[1], jalali[2])
    } catch (e: Exception) {
        this // در صورت خطا، همان رشته اصلی برگردانده می‌شود
    }
}
fun String.toJalaliFull(): String {
    return try {
        val formatter = DateTimeFormatter.ofPattern("EEE, dd MMM yyyy HH:mm:ss z", Locale.ENGLISH)
        val zoned = ZonedDateTime.parse(this, formatter)

        val jalali = gregorianToJalali(zoned.year, zoned.monthValue, zoned.dayOfMonth)
        val monthNames = arrayOf(
            "فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور",
            "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند"
        )

        val time = String.format("%02d:%02d", zoned.hour, zoned.minute)
        "${jalali[2]} ${monthNames[jalali[1] - 1]} ${jalali[0]} - $time"
    } catch (e: Exception) {
        this
    }
}
private fun gregorianToJalali(gy: Int, gm: Int, gd: Int): IntArray {
    val g_d_m = intArrayOf(0, 31, 59, 90, 120, 151, 181, 212, 243, 273, 304, 334)
    var gy2 = if (gm > 2) gy + 1 else gy
    var days = 355666 + (365 * gy) + ((gy2 + 3) / 4) - ((gy2 + 99) / 100) + ((gy2 + 399) / 400) + gd + g_d_m[gm - 1]
    var jy = -1595 + (33 * (days / 12053))
    days %= 12053
    jy += 4 * (days / 1461)
    days %= 1461
    if (days > 365) {
        jy += ((days - 1) / 365)
        days = (days - 1) % 365
    }
    val jm = if (days < 186) 1 + (days / 31) else 7 + ((days - 186) / 30)
    val jd = 1 + if (days < 186) (days % 31) else ((days - 186) % 30)
    return intArrayOf(jy, jm, jd)
}