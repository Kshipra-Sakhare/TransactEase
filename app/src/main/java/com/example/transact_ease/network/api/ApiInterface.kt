package com.example.transact_ease.network.api

import TransactionRequest
import com.example.transact_ease.data.model.Dashboard.DashboardRequest
import com.example.transact_ease.data.model.Dashboard.DashboardResponse
import com.example.transact_ease.data.model.JWT_Token.JwtRequest
import com.example.transact_ease.data.model.JWT_Token.TokenResponse
import com.example.transact_ease.data.model.OTPModels.OTPRequest
import com.example.transact_ease.data.model.OTPModels.OTPResponse
import com.example.transact_ease.data.model.Payment_Confirm.PaymentConfirmRequest
import com.example.transact_ease.data.model.Payment_Confirm.PaymentConfirmWrapper
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateRequest
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateResponse
import com.example.transact_ease.data.model.Reports.TransactionReportRequest
import com.example.transact_ease.data.model.Reports.TransactionReportResponse
import com.example.transact_ease.data.model.ResetPassword.ResetPasswordRequest
import com.example.transact_ease.data.model.ResetPassword.ResetPasswordResponse

import com.example.transact_ease.data.model.Search_Transaction.TransactionResponse
import com.example.transact_ease.data.model.UserLogin.LoginRequest
import com.example.transact_ease.data.model.UserLogin.UserResponse
import com.example.transact_ease.data.model.VoidTransactionConfirm.VoidConfirmRequest
import com.example.transact_ease.data.model.VoidTransactionConfirm.VoidConfirmResponse
import com.example.transact_ease.data.model.VoidTransactionCreate.VoidCreateRequest
import com.example.transact_ease.data.model.VoidTransactionCreate.VoidCreateResponse
import com.example.transact_ease.data.model.viewReceipt.viewReceiptRequest
import com.example.transact_ease.data.model.viewReceipt.viewReceiptResponse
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

    @POST("gateway/ResetPasswordBySelf")
    suspend fun ResetPassword(
        @Header("Authorization") token: String,
        @Body request: ResetPasswordRequest
    ): ResetPasswordResponse

    @POST("gateway/payment/receipt")
    fun getTransactionDetails(
        @Header("Authorization") token: String,
        @Body request: viewReceiptRequest
    ):Call<viewReceiptResponse>

    @POST("gateway/payment/create")
    fun generatePaymentCreateRequest(
        @Header("Authorization") token: String,
        @Body request: PaymentCreateRequest
    ):Call<PaymentCreateResponse>

    @POST("gateway/payment/confirm")
    fun generatePaymentConfirmRequest(
        @Header("Authorization") token: String,
        @Body request: PaymentConfirmRequest
    ):Call<PaymentConfirmWrapper>

    @POST("gateway/payment/void/create")
    fun generateVoidCreateRequest(
        @Header("Authorization") token: String,
        @Body request: VoidCreateRequest
    ):Call<VoidCreateResponse>

    @POST("gateway/payment/void/confirm")
    fun generateVoidConfirmRequest(
        @Header("Authorization") token: String,
        @Body request: VoidConfirmRequest
    ):Call<VoidConfirmResponse>

    @POST("gateway/GetMerchantDashboard")
    fun getDashboardData(
        @Header("Authorization") token: String,
        @Body request: DashboardRequest
    ):Call<DashboardResponse>

    @POST("gateway/GetAPOSTransactionReport")
    fun getTransactionReport(
        @Header("Authorization") token: String,
        @Body request: TransactionReportRequest
    ): Call<TransactionReportResponse>
}
