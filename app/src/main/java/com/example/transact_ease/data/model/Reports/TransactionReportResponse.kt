package com.example.transact_ease.data.model.Reports

data class TransactionReportResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: ResponseData
)

data class ResponseData(
    val summery: Summary,
    val transactions: List<Transaction>
)

data class Summary(
    val totalTransactions: Int,
    val totalAmount: String
)

data class Transaction(
    val merchantName: String,
    val mid: String,
    val terminalid: String,
    val location: String,
    val fromDate: String,
    val toDate: String,
    val transactionId: String,
    val transactionDate: String,
    val transactionAmount: Double,
    val transactionMode: String,
    val transactionStatus: String
)