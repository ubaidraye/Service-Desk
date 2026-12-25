package com.raye.servicedesk.domain.util

import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToLong

object TimeFormatter {
    private val inLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()

    fun pad2(n: Int): String = n.toString().padStart(2, '0')

    fun dateKey(epochMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return "${cal.get(Calendar.YEAR)}-${pad2(cal.get(Calendar.MONTH) + 1)}-${pad2(cal.get(Calendar.DAY_OF_MONTH))}"
    }

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String = dateKey(nowMillis)

    fun addDays(dateKey: String, days: Int): String {
        val cal = parseDateKey(dateKey) ?: return dateKey
        cal.add(Calendar.DAY_OF_MONTH, days)
        return dateKey(cal.timeInMillis)
    }

    fun parseDateKey(key: String): Calendar? {
        val parts = key.split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        return Calendar.getInstance().apply {
            set(y, m - 1, d, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }
    }

    fun timeHm(epochMillis: Long): String {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return "${pad2(cal.get(Calendar.HOUR_OF_DAY))}:${pad2(cal.get(Calendar.MINUTE))}"
    }

    fun minutesOfDay(epochMillis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = epochMillis }
        return cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    }

    fun shortDate(epochMillis: Long): String =
        SimpleDateFormat("d MMM", inLocale).format(Date(epochMillis))

    fun shortDateFromKey(key: String): String {
        val cal = parseDateKey(key) ?: return key
        return shortDate(cal.timeInMillis)
    }

    fun dayHeader(key: String): String {
        val cal = parseDateKey(key) ?: return key
        return SimpleDateFormat("d MMM yyyy", inLocale).format(cal.time)
    }

    fun headerDate(epochMillis: Long): String =
        SimpleDateFormat("EEE, d MMM", inLocale).format(Date(epochMillis))

    fun dateTimeShort(epochMillis: Long): String =
        "${shortDate(epochMillis)} ${timeHm(epochMillis)}"

    fun ago(fromMillis: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val mins = max(0L, ((nowMillis - fromMillis) / 60_000.0).roundToLong())
        return formatDurationMinutes(mins)
    }

    fun formatDurationMinutes(mins: Long): String = when {
        mins < 60 -> "${mins}m"
        mins < 1440 -> "${mins / 60}h ${pad2((mins % 60).toInt())}m"
        else -> "${mins / 1440}d ${(mins % 1440) / 60}h"
    }

    fun formatInr(amount: Double): String {
        val nf = NumberFormat.getCurrencyInstance(inLocale)
        nf.maximumFractionDigits = 0
        return nf.format(amount)
    }

    fun visitIdDatePrefix(dateKey: String): String =
        dateKey.removePrefix("20").replace("-", "")
}
