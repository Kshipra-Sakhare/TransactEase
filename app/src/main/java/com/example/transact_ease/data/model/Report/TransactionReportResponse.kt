package com.example.transact_ease.data.model.Report

data class TransactionReportResponse(
    val responseCode: String = "",
    val responseDesc: String = "",
    val responseTime: String = "",
    val responseData: ResponseData = ResponseData()
) {
    data class ResponseData(
        val summery: Summary = Summary(),
        val transactions: List<Transaction> = emptyList()
    )

    data class Summary(
        val totalTransactions: Int = 0,
        val totalAmount: String = ""
    )

    data class Transaction(
        val merchantName: String = "",
        val mid: String = "",
        val terminalid: String = "",
        val location: String = "",
        val fromDate: String = "",
        val toDate: String = "",
        val transactionId: String = "",
        val transactionDate: String = "",
        val transactionAmount: Double = 0.0,
        val transactionMode: String = "",
        val transactionStatus: String = ""
    )
}