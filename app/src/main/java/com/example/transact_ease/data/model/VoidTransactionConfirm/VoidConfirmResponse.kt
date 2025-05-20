package com.example.transact_ease.data.model.VoidTransactionConfirm

data class VoidConfirmResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: VoidConfirmResponseData
)

data class VoidConfirmResponseData(
    val receiptDetails: List<ReceiptDetail>
)

data class ReceiptDetail(
    val partytype: String,
    val uid: String,
    val mid: String,
    val tid: String,
    val transactionid: String,
    val transactiondate: String,
    val transactiontype: String,
    val transactionmode: String,
    val description: String,
    val instrumentnumber: String?,
    val instrumenttype: String?,
    val transactionamount: Int,
    val transactionstatus: Int,
    val debitcredit: String,
    val appid: String,
    val appversion: String,
    val customerName: String?,
    val bankName: String,
    val rrn: String,
    val apprCode: String?,
    val orderId: String,
    val invoiceId: String
)