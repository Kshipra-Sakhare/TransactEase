package com.example.transact_ease.utils

import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.random.Random

object TransactionUtils {
    fun generateTransactionId(): String {
        val timestamp = System.currentTimeMillis().toString().take(13) // First 13 digits
        val randomPart = (1000000000000..9999999999999).random().toString() // 12 random digits
        return timestamp + randomPart // 25-digit numeric string
    }

    fun generateOrderId(): String {
        val timestamp = System.currentTimeMillis().toString().take(10) // First 10 digits
        val randomPart = (1..20).map { Random.nextInt(0, 10) }.joinToString("") // 20 random digits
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
            .minusMillis(500)
            .atOffset(ZoneOffset.UTC)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss'Z'"))
        return currentDateTime
    }
}