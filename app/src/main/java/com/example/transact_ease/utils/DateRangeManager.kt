package com.example.transact_ease.utils

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

// Singleton to share date range between fragments
object DateRangeManager {
    // Format for displaying dates in UI
    val displayDateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

    // Format for API requests
    val apiDateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    // Default values
    private val fromCalendar: Calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }

    private val toCalendar: Calendar = Calendar.getInstance()

    // Current selection stored as Calendar objects (most flexible representation)
    var fromDate: Calendar = fromCalendar.clone() as Calendar
    var toDate: Calendar = toCalendar.clone() as Calendar

    // Get formatted dates for UI display
    fun getDisplayFromDate(): String = displayDateFormat.format(fromDate.time)
    fun getDisplayToDate(): String = displayDateFormat.format(toDate.time)

    // Get formatted dates for API
    fun getApiFromDate(): String = apiDateFormat.format(fromDate.time)
    fun getApiToDate(): String = apiDateFormat.format(toDate.time)

    // Update dates
    fun updateDateRange(newFromDate: Calendar, newToDate: Calendar) {
        fromDate = newFromDate.clone() as Calendar
        toDate = newToDate.clone() as Calendar
    }

    // Reset to default dates
    fun resetToDefault() {
        fromDate = fromCalendar.clone() as Calendar
        toDate = toCalendar.clone() as Calendar
    }
}