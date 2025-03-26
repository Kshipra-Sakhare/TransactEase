package com.example.transact_ease.data.model.Search_Transaction

data class TransactionResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: List<TransactionData>
)

data class TransactionData(
    val uid:String,
    val mid:String,
    val tid:String,
    val transactionId: String,
    val transactionDate: String,
    val transactionType: String,
    val transactionMode: String,
    val transactionAmount: Double,
    val transactionStatus: Int,
    val debitCredit: String,
    val rrn:String
)
