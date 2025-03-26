package com.example.transact_ease.data.model.viewReceipt


data class viewReceiptRequest(
    val headers: Headers,
    val requestDetails: requestDetails
)

data class Headers(
    val version: String,
    val participantId:String,
    val channelId:String
)

data class requestDetails(
    val filterType:String,
    val filterValue :String,
    val debitCredit:String,
    val status:String,
    val walletID:String,
    val walletAcNo:String,
    val transactionFromDate:String,
    val transactionToDate:String,
)
