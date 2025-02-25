package com.example.transact_ease.network

import TransactionRequest
import com.example.transact_ease.data.JWT_Token.JwtRequest
import com.example.transact_ease.data.JWT_Token.TokenResponse
import com.example.transact_ease.data.OTPModels.OTPRequest
import com.example.transact_ease.data.OTPModels.OTPResponse

import com.example.transact_ease.data.Search_Transaction.TransactionResponse
import com.example.transact_ease.data.UserLogin.LoginRequest
import com.example.transact_ease.data.UserLogin.UserResponse
import com.example.transact_ease.data.viewReceipt.viewReceiptRequest
import com.example.transact_ease.data.viewReceipt.viewReceiptResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST

interface ApiInterface {
    @Headers("Content-Type: application/json")
    @POST("gateway/auth")
    suspend fun getJwtToken(@Body request: JwtRequest): TokenResponse

    @POST("gateway/signin")
    suspend fun userLogin(
        @Header("Authorization") token: String,  //Pass JWT token as Authorization header
        @Body request: LoginRequest
    ): UserResponse

    @POST("gateway/transaction/history")
    fun getTransactionHistory(
        @Header("Authorization") token: String,
        @Body request: TransactionRequest
    ): Call<TransactionResponse>

    @POST("gateway/GetOtp")
    suspend fun sendWhatsAppOTP(
        @Header("Authorization") token: String,
        @Body request: OTPRequest
    ): OTPResponse

    @POST("gateway/ValidateOtp")
    suspend fun validateOTP(
        @Header("Authorization") authToken: String,
        @Body otpValidationRequest: OTPRequest
    ): OTPResponse

    @POST("gateway/payment/receipt")
    fun getTransactionDetails(
        @Header("Authorization") token: String,
        @Body request: viewReceiptRequest
    ):Call<viewReceiptResponse>
}