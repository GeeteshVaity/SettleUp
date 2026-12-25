package com.gdevs.settleup.data

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

fun startOfLocalDay(timeMillis: Long): Long =
    Calendar.getInstance().apply {
        timeInMillis = timeMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

fun tripDayDateMillis(startDateMillis: Long, dayNumber: Int): Long =
    Calendar.getInstance().apply {
        timeInMillis = startDateMillis
        add(Calendar.DAY_OF_MONTH, dayNumber - 1)
    }.timeInMillis

fun formatTripDate(timeMillis: Long): String =
    SimpleDateFormat("EEEE, MMM d, yyyy", Locale.getDefault()).format(Date(timeMillis))

fun currentTripDay(startDateMillis: Long, durationDays: Int, nowMillis: Long): Int? {
    val today = Calendar.getInstance().apply { timeInMillis = nowMillis }
    return (1..durationDays).firstOrNull { dayNumber ->
        val tripDate = Calendar.getInstance().apply {
            timeInMillis = tripDayDateMillis(startDateMillis, dayNumber)
        }
        tripDate.get(Calendar.ERA) == today.get(Calendar.ERA) &&
            tripDate.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
            tripDate.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR)
    }
}
