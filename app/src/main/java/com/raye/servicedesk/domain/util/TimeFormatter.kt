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

    // SimpleDateFormat, NumberFormat, and Calendar are not thread-safe; ThreadLocal avoids per-row ICU allocations safely.
    private val calendarLocal = object : ThreadLocal<Calendar>() {
        override fun initialValue(): Calendar = Calendar.getInstance()
    }
    private val shortDateFormatLocal = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("d MMM", inLocale)
    }
    private val dayHeaderFormatLocal = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("d MMM yyyy", inLocale)
    }
    private val headerDateFormatLocal = object : ThreadLocal<SimpleDateFormat>() {
        override fun initialValue(): SimpleDateFormat = SimpleDateFormat("EEE, d MMM", inLocale)
    }
    private val inrFormatLocal = object : ThreadLocal<NumberFormat>() {
        override fun initialValue(): NumberFormat =
            NumberFormat.getCurrencyInstance(inLocale).apply { maximumFractionDigits = 0 }
    }

    private fun cal(epochMillis: Long): Calendar =
        calendarLocal.get()!!.apply { timeInMillis = epochMillis }

    fun pad2(n: Int): String = n.toString().padStart(2, '0')

    fun dateKey(epochMillis: Long): String {
        val c = cal(epochMillis)
        return "${c.get(Calendar.YEAR)}-${pad2(c.get(Calendar.MONTH) + 1)}-${pad2(c.get(Calendar.DAY_OF_MONTH))}"
    }

    fun todayKey(nowMillis: Long = System.currentTimeMillis()): String = dateKey(nowMillis)

    fun addDays(dateKey: String, days: Int): String {
        val c = parseDateKey(dateKey) ?: return dateKey
        c.add(Calendar.DAY_OF_MONTH, days)
        return dateKey(c.timeInMillis)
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
        val c = cal(epochMillis)
        return "${pad2(c.get(Calendar.HOUR_OF_DAY))}:${pad2(c.get(Calendar.MINUTE))}"
    }

    fun minutesOfDay(epochMillis: Long): Int {
        val c = cal(epochMillis)
        return c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    }

    fun shortDate(epochMillis: Long): String =
        shortDateFormatLocal.get()!!.format(Date(epochMillis))

    fun shortDateFromKey(key: String): String {
        val c = parseDateKey(key) ?: return key
        return shortDate(c.timeInMillis)
    }

    fun dayHeader(key: String): String {
        val c = parseDateKey(key) ?: return key
        return dayHeaderFormatLocal.get()!!.format(c.time)
    }

    fun headerDate(epochMillis: Long): String =
        headerDateFormatLocal.get()!!.format(Date(epochMillis))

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

    fun formatInr(amount: Double): String =
        inrFormatLocal.get()!!.format(amount)

    fun visitIdDatePrefix(dateKey: String): String =
        dateKey.removePrefix("20").replace("-", "")
}
