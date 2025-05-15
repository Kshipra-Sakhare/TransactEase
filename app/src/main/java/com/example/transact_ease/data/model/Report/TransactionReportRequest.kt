package com.example.transact_ease.data.model.Report

data class TransactionReportRequest(
    val transaction: TransactionFilter
)

data class TransactionFilter(
    val transactionId: Filter,
    val transactionDate: DateFilter,
    val merchantId: Filter,  // Required by API but not used for filtering
    val terminalId: Filter   // Required by API but not used for filtering
)

data class Filter(
    val filterApplied: Boolean,
    val value: String
)

data class DateFilter(
    val filterApplied: Boolean,
    val fromValue: String,
    val toValue: String
)