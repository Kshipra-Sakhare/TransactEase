package com.example.transact_ease.data.model.Payment_Create

data class PaymentCreateResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: ResponseData
)

data class ResponseData(
    val transactionId: String,
    val token: String
)

