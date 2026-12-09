package com.foxxy.lightcode.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.IsoFields

object TimeKeys {
    private fun zone(): ZoneId = ZoneId.systemDefault()

    fun today(now: Long = System.currentTimeMillis()): LocalDate =
        Instant.ofEpochMilli(now).atZone(zone()).toLocalDate()

    fun epochDay(now: Long = System.currentTimeMillis()): Long = today(now).toEpochDay()

    fun dayKey(now: Long = System.currentTimeMillis()): String = today(now).toString()

    fun weekKey(now: Long = System.currentTimeMillis()): String {
        val date = today(now)
        val year = date.get(IsoFields.WEEK_BASED_YEAR)
        val week = date.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)
        return "$year-W${week.toString().padStart(2, '0')}"
    }

    fun monthKey(now: Long = System.currentTimeMillis()): String {
        val date = today(now)
        return "${date.year}-${date.monthValue.toString().padStart(2, '0')}"
    }

    fun startOfDay(now: Long = System.currentTimeMillis()): Long =
        today(now).atStartOfDay(zone()).toInstant().toEpochMilli()

    fun startOfWeek(now: Long = System.currentTimeMillis()): Long {
        val date = today(now)
        val monday = date.minusDays((date.dayOfWeek.value - 1).toLong())
        return monday.atStartOfDay(zone()).toInstant().toEpochMilli()
    }

    fun startOfMonth(now: Long = System.currentTimeMillis()): Long {
        val date = today(now)
        return date.withDayOfMonth(1).atStartOfDay(zone()).toInstant().toEpochMilli()
    }

    fun startOfYear(now: Long = System.currentTimeMillis()): Long {
        val date = today(now)
        return date.withDayOfYear(1).atStartOfDay(zone()).toInstant().toEpochMilli()
    }

    fun questPeriod(period: String, now: Long = System.currentTimeMillis()): String = when (period) {
        "daily" -> dayKey(now)
        "weekly" -> weekKey(now)
        "monthly" -> monthKey(now)
        else -> "static"
    }
}
