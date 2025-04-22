package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.print.*
import android.util.Log
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.R
import com.example.transact_ease.data.model.viewReceipt.Headers
import com.example.transact_ease.data.model.viewReceipt.TransactionDetails
import com.example.transact_ease.data.model.viewReceipt.requestDetails
import com.example.transact_ease.data.model.viewReceipt.viewReceiptRequest
import com.example.transact_ease.data.model.viewReceipt.viewReceiptResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.LanguageUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class viewReceipt : AppCompatActivity() {
    val TAG = "TransactEase"
    private var paymentMode : String?=""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_receipt)

        applyTranslations()

        val transactionId = intent.getStringExtra("transactionId") ?: "N/A"
        Log.e(TAG, "Viewing Receipt for TID: $transactionId")

        paymentMode=intent.getStringExtra("PAYMENT_MODE")

        if(paymentMode=="IzzyPay SmartCard" || paymentMode=="PaymentGateway"){
            val cardNumberLayout = findViewById<TableRow>(R.id.cardNumberLayout)
            cardNumberLayout.visibility = View.VISIBLE

            val AIDLayout = findViewById<TableRow>(R.id.AIDLayout)
            AIDLayout.visibility = View.VISIBLE

            val cardTypeLayout = findViewById<TableRow>(R.id.cardTypeLayout)
            cardTypeLayout.visibility = View.VISIBLE
        }

        getTransactionDetails(transactionId)

        findViewById<Button>(R.id.printreceipt).setOnClickListener {
            printReceipt()
        }
    }

    private fun applyTranslations() {
        findViewById<TextView>(R.id.appTitle).text = LanguageUtils.getString(this, "payment_success.banner")
        findViewById<TextView>(R.id.tvPaymentSuccessful).text = LanguageUtils.getString(this, "payment_success.payment_successful")
        findViewById<Button>(R.id.home_vs).text = LanguageUtils.getString(this, "payment_success.back_to_dashboard")
        findViewById<Button>(R.id.printreceipt).text = LanguageUtils.getString(this, "payment_success.print_receipt")
    }

    fun onHomeButtonClicked(view: View) {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun getTransactionDetails(transactionId: String) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token.isNullOrEmpty()) {
            Toast.makeText(this, LanguageUtils.getString(this, "payment_success.user_not_authenticated"), Toast.LENGTH_SHORT).show()
            return
        }

        val request = viewReceiptRequest(
            headers = Headers("1", "CORP001", "1"),
            requestDetails = requestDetails("TransactionID", transactionId, "", "", "", "", "", "")
        )

        RetrofitClient.instance.getTransactionDetails("Bearer $token", request)
            .enqueue(object : Callback<viewReceiptResponse> {
                override fun onResponse(call: Call<viewReceiptResponse>, response: Response<viewReceiptResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let { receipt ->
                            if (receipt.responseCode == "0") {
                                populateReceipt(receipt)
                            }
                        }
                    } else {
                        Log.e(TAG, "Response Failed: ${response.errorBody()?.string()}")
                    }
                }

                override fun onFailure(call: Call<viewReceiptResponse>, t: Throwable) {
                    Log.e(TAG, "Request Failed: ${t.message}")
                }
            })
    }

    private fun populateReceipt(receipt: viewReceiptResponse) {
        val txn = receipt.responseData.firstOrNull { it.debitCredit == "Credit" } ?: return
        paymentMode = receipt.responseData.firstOrNull()?.transactionMode

        Log.d(TAG, txn.toString())

        if(paymentMode!="Cash"){
            findViewById<TableRow>(R.id.cardNumberLayout).visibility = View.VISIBLE
            findViewById<TableRow>(R.id.AIDLayout).visibility = View.VISIBLE
            findViewById<TableRow>(R.id.cardTypeLayout).visibility = View.VISIBLE
        }

        // Parse the original date string
        val originalFormat = DateTimeFormatter.ISO_DATE_TIME
        val targetFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")

        runOnUiThread {
            findViewById<TextView>(R.id.amount).text = "₹${txn.transactionAmount}"
            findViewById<TextView>(R.id.merchantName).text = "Sai Petroleum"
            findViewById<TextView>(R.id.address).text = "JM ROAD PUNE"
            findViewById<TextView>(R.id.bankName).text = txn.bankName
            findViewById<TextView>(R.id.paymentMode).text = txn.transactionMode
            findViewById<TextView>(R.id.authCode).text = txn.apprCode
            // Convert and format the date
            val dateTime = LocalDateTime.parse(txn.transactionDate, originalFormat)
            findViewById<TextView>(R.id.dateTime).text = dateTime.format(targetFormat)
            findViewById<TextView>(R.id.rrn).text = txn.rrn
            findViewById<TextView>(R.id.trxnIdText).text = txn.transactionId
            findViewById<TextView>(R.id.orderIdText).text = txn.orderId
            findViewById<TextView>(R.id.cardNumber).text = txn.instrumentNumber
            findViewById<TextView>(R.id.AID).text = txn.appid
            findViewById<TextView>(R.id.acquiringBank).text = txn.bankName
            findViewById<TextView>(R.id.cardType).text = txn.instrumentType
            findViewById<TextView>(R.id.appLabel).text = "IzzyPay"
            findViewById<TextView>(R.id.transactionType).text = txn.transactionType
            findViewById<TextView>(R.id.serialNumber).text = txn.serialNumber
            findViewById<TextView>(R.id.MidText).text = txn.mid
            findViewById<TextView>(R.id.TidText).text = txn.tid
        }
    }

    private fun printReceipt() {
        // Get all the text views with their values
        val transactionDetails = collectTransactionDetails()

        Log.d(TAG, transactionDetails.toString())

        // Start PrinterActivity with the transaction details
        val intent = Intent(this, PrinterActivity::class.java)
        intent.putExtra("TRANSACTION_DETAILS", transactionDetails)
        intent.putExtra("PAYMENT_MODE",paymentMode)
        startActivity(intent)
    }

    private fun collectTransactionDetails(): TransactionDetails {
        return TransactionDetails(
            amount = findViewById<TextView>(R.id.amount).text.toString(),
            merchantName = findViewById<TextView>(R.id.merchantName).text.toString(),
            address = findViewById<TextView>(R.id.address).text.toString(),
            bankName = findViewById<TextView>(R.id.bankName).text.toString(),
            paymentMode = findViewById<TextView>(R.id.paymentMode).text.toString(),
            authCode = findViewById<TextView>(R.id.authCode).text.toString(),
            dateTime = findViewById<TextView>(R.id.dateTime).text.toString(),
            rrn = findViewById<TextView>(R.id.rrn).text.toString(),
            transactionId = findViewById<TextView>(R.id.trxnIdText).text.toString(),
            orderId = findViewById<TextView>(R.id.orderIdText).text.toString(),
            cardNumber = findViewById<TextView>(R.id.cardNumber).text.toString(),
            aid = findViewById<TextView>(R.id.AID).text.toString(),
            apprCode = findViewById<TextView>(R.id.apprCode).text.toString(),
            acquiringBank = findViewById<TextView>(R.id.acquiringBank).text.toString(),
            cardType = findViewById<TextView>(R.id.cardType).text.toString(),
            appLabel = findViewById<TextView>(R.id.appLabel).text.toString(),
            transactionType = findViewById<TextView>(R.id.transactionType).text.toString(),
            serialNumber = findViewById<TextView>(R.id.serialNumber).text.toString(),
            mid = findViewById<TextView>(R.id.MidText).text.toString(),
            tid = findViewById<TextView>(R.id.TidText).text.toString()
        )
    }

    override fun onResume() {
        super.onResume()
        applyTranslations()
    }
}