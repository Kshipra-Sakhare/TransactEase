package com.example.transact_ease.data.model.Payment_Create


data class PaymentCreateRequest(
    val header: Headers,
    val transaction: Transaction_Create,
    val partyDetails: PartyDetails
)

data class Headers(
    val requestId: String,
    val requestTime: String,
    val requestType: String,
    val version: String,
    val channelId: String,
    val participantId: String,
    val branchId: String?,
    val mid: String,
    val tid: String,
    val appID: String,
    val appVersion: String,
    val userId: String
)


data class Transaction_Create(
    val transactionId: String,
    val transactionDate: String,
    val transactionType: String,
    val transactionMode: String,
    val description: String?,
    val instrumentNumber: String,
    val instrumentType: String,
    val instrumentPIN: String,
    val debitCredit: String,
    val currency: String,
    val transactionAmount: Double,
    val chargeApplicable: Boolean,
    val chargeDescription: String?,
    val chargeAmount: Double,
    val gst: String?,
    val gstAmount: Double,
    val totalAmount: Double,
    val transactionStatus: String,
    val orderId: String,
    val invoiceId: String
)

data class PartyDetails(
    val debit: Party,
    val credit: Party
)

data class Party(
    val partyType: String,
    val walletId: String,
    val walletAcNo: String,
    val qrCode: String? = null // Only applicable for credit party
)

