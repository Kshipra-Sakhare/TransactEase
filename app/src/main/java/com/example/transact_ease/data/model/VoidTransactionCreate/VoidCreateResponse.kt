package com.example.transact_ease.data.model.VoidTransactionCreate

data class VoidCreateResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: List<VoidResponseData>
)

data class VoidResponseData(
    val transactionId: String,
    val voidTransactionId: String,
    val initiatedBy: String,
    val initiatedDate: String,
    val status: String,
    val remark: String
)
