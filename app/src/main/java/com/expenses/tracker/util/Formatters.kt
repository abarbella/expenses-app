package com.expenses.tracker.util

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.Month
import java.time.YearMonth

object Formatters {

    fun formatCents(cents: Long): String {
        val negative = cents < 0
        val absCents = kotlin.math.abs(cents)
        val euros = absCents / 100
        val remainder = absCents % 100
        val prefix = if (negative) "-" else ""
        return "$prefix$euros,${remainder.toString().padStart(2, '0')}"
    }

    fun italianMonthLower(month: Month): String = when (month) {
        Month.JANUARY -> "gennaio"
        Month.FEBRUARY -> "febbraio"
        Month.MARCH -> "marzo"
        Month.APRIL -> "aprile"
        Month.MAY -> "maggio"
        Month.JUNE -> "giugno"
        Month.JULY -> "luglio"
        Month.AUGUST -> "agosto"
        Month.SEPTEMBER -> "settembre"
        Month.OCTOBER -> "ottobre"
        Month.NOVEMBER -> "novembre"
        Month.DECEMBER -> "dicembre"
    }

    fun italianMonthUpper(month: Month): String = italianMonthLower(month).uppercase()

    fun italianMonthShortUpper(month: Month): String = when (month) {
        Month.JANUARY -> "GEN"
        Month.FEBRUARY -> "FEB"
        Month.MARCH -> "MAR"
        Month.APRIL -> "APR"
        Month.MAY -> "MAG"
        Month.JUNE -> "GIU"
        Month.JULY -> "LUG"
        Month.AUGUST -> "AGO"
        Month.SEPTEMBER -> "SET"
        Month.OCTOBER -> "OTT"
        Month.NOVEMBER -> "NOV"
        Month.DECEMBER -> "DIC"
    }

    fun italianDayOfWeekShortUpper(dayOfWeek: DayOfWeek): String = when (dayOfWeek) {
        DayOfWeek.MONDAY -> "LUN"
        DayOfWeek.TUESDAY -> "MAR"
        DayOfWeek.WEDNESDAY -> "MER"
        DayOfWeek.THURSDAY -> "GIO"
        DayOfWeek.FRIDAY -> "VEN"
        DayOfWeek.SATURDAY -> "SAB"
        DayOfWeek.SUNDAY -> "DOM"
    }

    fun formatDayHeader(date: LocalDate): String {
        val dow = italianDayOfWeekShortUpper(date.dayOfWeek)
        val day = date.dayOfMonth
        val mon = italianMonthShortUpper(date.month)
        return "$dow $day $mon"
    }

    fun formatMonthTitle(ym: YearMonth, currentYear: Int): String {
        val base = italianMonthLower(ym.month)
        return if (ym.year == currentYear) base else "$base ${ym.year}"
    }

    fun parseInputToCents(input: String): Long {
        if (input.isBlank()) return 0L
        val normalized = input.replace('.', ',')
        val parts = normalized.split(',')
        val euros = parts.getOrNull(0)?.toLongOrNull() ?: 0L
        val centsRaw = parts.getOrNull(1) ?: ""
        val cents = when (centsRaw.length) {
            0 -> 0L
            1 -> (centsRaw.toLongOrNull() ?: 0L) * 10L
            else -> centsRaw.take(2).toLongOrNull() ?: 0L
        }
        return euros * 100L + cents
    }

    fun centsToEditableString(cents: Long): String {
        if (cents <= 0L) return ""
        val euros = cents / 100L
        val rem = cents % 100L
        return if (rem == 0L) {
            euros.toString()
        } else {
            "$euros,${rem.toString().padStart(2, '0')}"
        }
    }
}
