package com.example.transact_ease.data.model.VoidTransactionConfirm

data class VoidConfirmRequest(
    val voidConfirmHeader: VoidConfirmHeader,
    val voidConfirmTransaction: VoidConfirmTransaction
)

data class VoidConfirmHeader(
    val requestId: String,
    val requestTime: String,
    val requestType: String,
    val version: String,
    val channelId: Int
)

data class VoidConfirmTransaction(
    val token: String,
    val transactionId: String,
    val voidTransactionId: String,
    val voidStatus: String,
    val voidResponseCode: String,
    val voidResponseMessage: String
)
