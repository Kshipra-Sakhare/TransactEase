package com.example.transact_ease.data.Search_Transaction
data class TransactionRequest(
    val headers: Headers,
    val requestDetails: RequestDetails
)

data class Headers(
    val version: String = "1",
    val participantId: String = "CORP001",
    val channelId: String = "1"
)

data class RequestDetails(
    val filterType: String = "TransactionID",
    val filterValue: String,
    val debitCredit: String = "",
    val status: String = "",
    val walletId: String = "",
    val walletAcNo: String = "",
    val transactionFromDate: String = "2025-01-29T06:09:58.858Z",
    val transactionToDate: String = "2025-01-31T06:09:58.858Z"
)
