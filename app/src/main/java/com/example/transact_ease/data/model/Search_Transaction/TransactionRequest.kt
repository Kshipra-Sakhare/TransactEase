data class TransactionRequest(
    val transaction: TransactionFilter
)

data class TransactionFilter(
    val customerRefId: FilterValue<String>,
    val transactionId: FilterValue<String>,
    val transactionDate: DateRangeFilter,
    val transactionAmount: AmountRangeFilter,
    val transactionStatus: FilterValue<String>,
    val paymentMode: FilterList<String>,
    val debitCredit: FilterValue<String>
)

data class FilterValue<T>(
    val filterApplied: Boolean,
    val value: T
)

data class FilterList<T>(
    val filterApplied: Boolean,
    val values: List<T>
)

data class DateRangeFilter(
    val filterApplied: Boolean,
    val fromValue: String,
    val toValue: String
)

data class AmountRangeFilter(
    val filterApplied: Boolean,
    val minValue: Int,
    val maxValue: Int
)
