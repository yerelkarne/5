package com.leosoft.kendinekoc.util

import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

object DateUtils {
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    fun todayString(): String = LocalDate.now().format(formatter)

    fun format(date: LocalDate): String = date.format(formatter)

    fun datesForLastDays(days: Int): List<String> {
        val today = LocalDate.now()
        return (days - 1 downTo 0).map { today.minusDays(it.toLong()).format(formatter) }
    }

    fun datesForLastDaysFrom(dateString: String, days: Int): List<String> {
        val baseDate = LocalDate.parse(dateString, formatter)
        return (days - 1 downTo 0).map { baseDate.minusDays(it.toLong()).format(formatter) }
    }

    fun formatEpochMillis(epochMillis: Long): String {
        val date = java.time.Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date.format(formatter)
    }

    fun isSameDay(epochMillis: Long): Boolean {
        val date = java.time.Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault()).toLocalDate()
        return date == LocalDate.now()
    }

    fun toEpochMillis(dateString: String): Long {
        val date = LocalDate.parse(dateString, formatter)
        return date.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
