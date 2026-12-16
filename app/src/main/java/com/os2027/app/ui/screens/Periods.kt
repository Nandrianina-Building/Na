package com.os2027.app.ui.screens

import com.os2027.app.data.TxEntity
import com.os2027.app.util.D
import java.time.YearMonth

/** Dépenses et revenus regroupés par période (semaine, mois, année) avec la période précédente en comparaison. */
data class Buckets(
    val labels: List<String>,
    val tips: List<String>,
    val exp: List<Long>,
    val inc: List<Long>,
    val prevExp: Long,
    val prevInc: Long
)

fun buildBuckets(tx: List<TxEntity>, period: Int, today: Long): Buckets {
    fun sum(type: Int, from: Long, to: Long) = tx.filter { it.type == type && it.day in from..to }.sumOf { it.amountCents }
    fun sumMonth(type: Int, m: YearMonth) = tx.filter { it.type == type && YearMonth.from(D.date(it.day)) == m }.sumOf { it.amountCents }
    return when (period) {
        0 -> {
            val days = (6 downTo 0).map { today - it }
            Buckets(
                labels = days.map { D.weekdayShort(it) },
                tips = days.map { D.fmt(it, "d MMM") },
                exp = days.map { sum(0, it, it) },
                inc = days.map { sum(1, it, it) },
                prevExp = sum(0, today - 13, today - 7),
                prevInc = sum(1, today - 13, today - 7)
            )
        }
        1 -> {
            val ends = (0..5).map { today - 25 + 5L * it }
            Buckets(
                labels = ends.map { D.dayOfMonth(it).toString() },
                tips = ends.map { "jusqu'au " + D.fmt(it, "d MMM") },
                exp = ends.map { sum(0, it - 4, it) },
                inc = ends.map { sum(1, it - 4, it) },
                prevExp = sum(0, today - 59, today - 30),
                prevInc = sum(1, today - 59, today - 30)
            )
        }
        else -> {
            val now = YearMonth.now()
            val months = (11 downTo 0).map { now.minusMonths(it.toLong()) }
            Buckets(
                labels = months.map { D.monthShortOf(it).take(1).uppercase() },
                tips = months.map { D.monthShortOf(it) + " " + it.year },
                exp = months.map { sumMonth(0, it) },
                inc = months.map { sumMonth(1, it) },
                prevExp = (12..23).sumOf { sumMonth(0, now.minusMonths(it.toLong())) },
                prevInc = (12..23).sumOf { sumMonth(1, now.minusMonths(it.toLong())) }
            )
        }
    }
}
