package com.example.transact_ease.utils

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.random.Random

object TransactionUtils {
    fun generateTransactionId(): String {
        val timestamp = System.currentTimeMillis().toString().take(7) // First 7 digits
        val randomPart = (100000000..999999999).random().toString() // 8 random digits
        return timestamp + randomPart // 15-digit numeric string
    }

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
            .atOffset(ZoneOffset.UTC)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))
        return currentDateTime
    }
}