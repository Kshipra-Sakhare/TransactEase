package com.example.transact_ease.data.model.OTPModels

data class OTPRequest(
    val requestid: String,
    val otp: String,
    val userid: String,
    val mobilenumber: String,
    val purpose: String,
    val enteredotp: String,
    val createdby: String,
    val placeholder: String,
    val templateId: Int
)
