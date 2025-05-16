package com.example.transact_ease.data.model.Reports

data class TransactionReportRequest(
    val transaction: TransactionFilter
)

data class TransactionFilter(
    val transactionId: FilterValue,
    val terminalId: FilterValue,
    val merchantId: FilterValue,
    val transactionDate: DateRangeFilter
)

data class FilterValue(
    val filterApplied: Boolean,
    val value: String
)

data class DateRangeFilter(
    val filterApplied: Boolean,
    val fromValue: String,
    val toValue: String
)
