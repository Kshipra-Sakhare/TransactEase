package com.example.transact_ease.data.model.viewReceipt

import java.io.Serializable


class TransactionDetails // Constructor
    (// Getters
    val amount: String, val merchantName: String, val address: String, val bankName: String,
    val paymentMode: String, val authCode: String, val dateTime: String, val rrn: String,
    val transactionId: String, val orderId: String, val cardNumber: String, val bankMID: String,
    val bankTID: String, val aid: String, val apprCode: String, val acquiringBank: String,
    val cardType: String, val appLabel: String, val transactionType: String,
    val serialNumber: String, val mid: String, val tid: String
) : Serializable
