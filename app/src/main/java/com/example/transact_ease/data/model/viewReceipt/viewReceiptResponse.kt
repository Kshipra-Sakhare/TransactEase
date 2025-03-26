package com.example.transact_ease.data.model.viewReceipt

data class viewReceiptResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: List<TransactionData>
)

data class TransactionData(
    val uid: String,
    val mid: String,
    val tid: String,
    val transactionId: String,
    val transactionDate: String,
    val transactionType: String,
    val transactionMode: String,
    val description: String,
    val instrumentNumber: String,
    val instrumentType: String,
    val transactionAmount: Int,
    val transactionStatus: Int,
    val debitCredit: String,
    val appid: String,
    val appVersion: String,
    val customerRefId: String,
    val bankName: String,
    val rrn: String,
    val apprCode: String?,
    val serialNumber: String,
    val bankMID: String,
    val bankTID: String,
    val orderId: String?,
    val invoiceId: String?
)

