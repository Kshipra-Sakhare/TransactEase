package com.example.transact_ease.data.model.VoidTransactionCreate

data class VoidCreateRequest(
    val header: VoidCreateHeader,
    val transaction: VoidCreateTransaction
)

data class VoidCreateHeader(
    val requestId: String,
    val requestTime: String,
    val requestType: String,
    val version: String,
    val channelId: Int,
    val participantId: String,
    val mid: String,
    val tid: String,
    val userId: String
)

data class VoidCreateTransaction(
    val transactionId: String,
    val transactionDate: String,
    val transactionMode: String,
    val voidRemark: String
)
