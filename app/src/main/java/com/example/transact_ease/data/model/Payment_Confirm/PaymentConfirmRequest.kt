package com.example.transact_ease.data.model.Payment_Confirm

data class PaymentConfirmRequest(
    val header: Headers,
    val transaction: TransactionConfirm
)

data class Headers(
    val requestId: String,
    val requestTime: String,
    val requestType: String,
    val version: String,
    val channelId: String
)

data class TransactionConfirm(
    val token: String,
    val transactionId: String,
    val instrumentNumber: String,
    val instrumentType: String,
    val transactionStatus: String,
    val orderId: String,
    val invoiceId: String,
    val paymentReferenceId: String,
    val paymentDate: String,
    val paymentAddInfo: String,
    val responseCode: String,
    val responseMessage: String
)

