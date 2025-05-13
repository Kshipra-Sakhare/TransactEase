package com.example.transact_ease.utils

import android.icu.text.SimpleDateFormat
import android.icu.util.TimeZone
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.random.Random

object TransactionUtils {

    fun generateOrderId(): String {
        val timestamp = System.currentTimeMillis().toString().take(8) // First 8 digits
        val randomPart = (1..7).map { Random.nextInt(0, 10) }.joinToString("") // 7 random digits
        return timestamp + randomPart // 25-digit numeric string
    }

    fun generateInvoiceId(): String {
        val timestamp = System.currentTimeMillis().toString().take(15) // First 15 digits
        val randomPart = (1..10).map { Random.nextInt(0, 10) }.joinToString("") // 10 random digits
        return timestamp + randomPart // 25-digit numeric string
    }

    fun generateRequestId(): String {
        val timestamp = System.currentTimeMillis().toString().take(8) // First 8 digits
        val randomPart = (1..17).map { Random.nextInt(0, 10) }.joinToString("") // 17 random digits
        return timestamp + randomPart // 25-digit numeric string
    }

    fun generatePaymentReferenceId(): String {
        val prefix = "IZ" // Fixed 2-letter prefix
        val timestamp = System.currentTimeMillis().toString().take(10) // First 10 digits
        val randomPart = (1..13).map { Random.nextInt(0, 10) }.joinToString("") // 13 random digits
        return prefix + timestamp + randomPart // Ensures exactly 25-character reference ID
    }

    fun createTimestamp(): String? {
        val currentDateTime = Instant.now()
            .atOffset(ZoneOffset.of("+05:30")) // IST is UTC+05:30
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))
        return currentDateTime
    }

    // Helper function to format UTC ISO string to IST display format
    fun formatToIST(isoDateString: String): String {
        try {
            val utcFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            utcFormat.timeZone = TimeZone.getTimeZone("UTC")

            val date = utcFormat.parse(isoDateString) ?: return isoDateString

            val istFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
            istFormat.timeZone = TimeZone.getTimeZone("Asia/Kolkata") // IST timezone

            return istFormat.format(date)
        } catch (e: Exception) {
            return isoDateString // Return original string if parsing fails
        }
    }
}