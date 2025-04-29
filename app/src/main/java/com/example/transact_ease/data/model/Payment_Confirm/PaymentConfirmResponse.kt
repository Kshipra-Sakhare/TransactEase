package com.example.transact_ease.data.model.Payment_Confirm

// Main wrapper class that matches the entire JSON response
data class PaymentConfirmWrapper(
    val result: PaymentConfirmResponse,
    val id: Int,
    val exception: String?,
    val status: Int,
    val isCanceled: Boolean,
    val isCompleted: Boolean,
    val isCompletedSuccessfully: Boolean,
    val creationOptions: Int,
    val asyncState: String?,
    val isFaulted: Boolean
)

//PaymentConfirmResponse class (nested inside the wrapper)
data class PaymentConfirmResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: ResponseData
)

data class ResponseData(
    val receiptDetails: List<ReceiptDetail>
)

data class ReceiptDetail(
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
    val partyType: String,
    val appid: String,
    val appVersion: String,
    val bankName: String,
    val rrn: String,
    val apprCode: String
)