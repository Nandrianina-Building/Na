package com.os2027.app.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.util.Locale

object D {
    val FR: Locale = Locale.FRENCH

    fun today(): Long = LocalDate.now().toEpochDay()
    fun date(day: Long): LocalDate = LocalDate.ofEpochDay(day)

    fun fmt(day: Long?, pattern: String): String =
        if (day == null) "Sans date" else date(day).format(DateTimeFormatter.ofPattern(pattern, FR))

    fun rel(day: Long?, pattern: String): String {
        if (day == null) return "Sans date"
        val t = today()
        return when (day) {
            t -> "Aujourd'hui"
            t + 1 -> "Demain"
            t - 1 -> "Hier"
            else -> fmt(day, pattern)
        }
    }

    fun longDay(day: Long): String =
        date(day).format(DateTimeFormatter.ofPattern("EEEE d MMMM", FR)).replaceFirstChar { it.uppercase() }

    fun monthTitle(ym: YearMonth): String =
        ym.format(DateTimeFormatter.ofPattern("MMMM yyyy", FR)).replaceFirstChar { it.uppercase() }

    fun monthShort(day: Long): String =
        date(day).month.getDisplayName(java.time.format.TextStyle.SHORT, FR).replace(".", "")

    fun monthShortOf(ym: YearMonth): String =
        ym.month.getDisplayName(java.time.format.TextStyle.SHORT, FR).replace(".", "")

    fun weekdayShort(day: Long): String =
        date(day).dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, FR).replace(".", "").take(3)

    fun dayOfMonth(day: Long): Int = date(day).dayOfMonth

    /** Jour local correspondant à un horodatage en millisecondes. */
    fun dayOf(ms: Long): Long = Instant.ofEpochMilli(ms).atZone(ZoneId.systemDefault()).toLocalDate().toEpochDay()

    /** Le sélecteur de date Material renvoie des millisecondes UTC. */
    fun millisToDay(ms: Long): Long = Instant.ofEpochMilli(ms).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay()
    fun dayToMillis(day: Long): Long = day * 86_400_000L

    fun minutesToText(m: Int?): String = if (m == null) "" else "%02d:%02d".format(m / 60, m % 60)

    fun parseTime(text: String): Int? {
        val t = text.trim()
        if (t.isEmpty()) return null
        val parts = t.split(":", "h", "H")
        if (parts.size != 2) return null
        val h = parts[0].trim().toIntOrNull() ?: return null
        val m = parts[1].trim().toIntOrNull() ?: 0
        return if (h in 0..23 && m in 0..59) h * 60 + m else null
    }
}

object Money {
    private val zeroDecimals = setOf("MGA", "XOF", "XAF", "JPY", "KRW")

    fun parse(text: String): Long? {
        val v = text.trim().replace(" ", "").replace(",", ".").toDoubleOrNull() ?: return null
        if (v < 0) return null
        return Math.round(v * 100)
    }

    fun format(cents: Long, currency: String): String {
        val sym = DecimalFormatSymbols(Locale.FRANCE).apply {
            groupingSeparator = ' '
            decimalSeparator = ','
        }
        val df = DecimalFormat(if (currency in zeroDecimals) "#,##0" else "#,##0.00", sym)
        return df.format(cents / 100.0) + " " + currency
    }

    fun plain(cents: Long): String =
        if (cents % 100L == 0L) (cents / 100L).toString() else String.format(Locale.US, "%.2f", cents / 100.0)
}
