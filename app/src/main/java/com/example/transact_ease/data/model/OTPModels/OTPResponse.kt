package com.example.transact_ease.data.model.OTPModels

data class OTPResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseData: OTPResponseData?
)

data class OTPResponseData(
    val otp: String,
    val requestid: String,
    val mobilenumber: String,
    val createddate: String,
    val expiresat: String,
    val issued: Boolean
)