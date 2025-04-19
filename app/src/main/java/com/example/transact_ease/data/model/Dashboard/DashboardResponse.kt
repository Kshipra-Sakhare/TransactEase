package com.example.transact_ease.data.model.Dashboard

data class DashboardResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: List<SalesData>
)
data class SalesData(
    val totalSales: Int,
    val totalOrders: Int,
    val paymentMode: List<PaymentMode>,
    val topFiveTxn: List<Transaction>
)

data class PaymentMode(
    val paymentMode: String,
    val totalTransactionAmount: Double
)

data class Transaction(
    val uid: String,
    val participantid: String,
    val channelid: Int,
    val mid: String,
    val tid: String,
    val appid: String,
    val appversion: String,
    val authid: String?,
    val transactionid: String,
    val transactiondate: String,
    val transactiontype: String,
    val transactionmode: String,
    val description: String,
    val instrumentnumber: String?,
    val instrumenttype: String?,
    val currency: String,
    val transactionamount: Double,
    val chargeapplicable: Boolean,
    val chargedescription: String,
    val chargeamount: Double,
    val gst: String,
    val gstamount: Double,
    val totalamount: Double,
    val transactionstatus: Int,
    val paymentreferenceid: String,
    val paymentdate: String,
    val responsecode: String?,
    val responsemessage: String?,
    val reversaltransactionid: String?,
    val createdby: String,
    val createddate: String,
    val retrycount: Int,
    val processeddate: String?,
    val processremark: String?,
    val settlementstatus: Int,
    val reconmode: String?,
    val manualadjustmentby: String?,
    val manualadjustmentdate: String?,
    val manualadjustmentrefid: String?,
    val manualadjustmentamount: Double?,
    val manualadjustmentremark: String?,
    val settlementdate: String?,
    val branchid: String?,
    val txnsubtype: String?,
    val payerwalletid: String,
    val recipientwalletid: String,
    val paymentaddinfo: String,
    val orderId: String?,
    val invoiceId: String?
)
