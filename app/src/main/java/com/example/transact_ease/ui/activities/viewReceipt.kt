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
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class viewReceipt : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_receipt)

        val transactionId = intent.getStringExtra("transactionId") ?: "N/A"
        Log.e("TRANSACTEASE", "Viewing Receipt for TID: $transactionId")

        getTransactionDetails(transactionId)

        findViewById<Button>(R.id.printreceipt).setOnClickListener {
            printReceipt()
        }
    }

    fun onHomeButtonClicked(view: View) {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun getTransactionDetails(transactionId: String) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token.isNullOrEmpty()) {
            Toast.makeText(this, "User Not Authenticated", Toast.LENGTH_SHORT).show()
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
                        Log.e("TRANSACTEASE", "Response Failed: ${response.errorBody()?.string()}")
                    }
                }

                override fun onFailure(call: Call<viewReceiptResponse>, t: Throwable) {
                    Log.e("TRANSACTEASE", "Request Failed: ${t.message}")
                }
            })
    }

    private fun populateReceipt(receipt: viewReceiptResponse) {
        val txn = receipt.responseData.firstOrNull { it.debitCredit == "Credit" } ?: return

        Log.d("TRANSACTEASE", txn.toString())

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
            findViewById<TextView>(R.id.bankMID).text = txn.bankMID
            findViewById<TextView>(R.id.bankTID).text = txn.bankTID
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

        Log.d("Passing Transaction Details to Printer Activity", transactionDetails.toString())

        // Start PrinterActivity with the transaction details
        val intent = Intent(this, PrinterActivity::class.java)
        intent.putExtra("TRANSACTION_DETAILS", transactionDetails)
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
            bankMID = findViewById<TextView>(R.id.bankMID).text.toString(),
            bankTID = findViewById<TextView>(R.id.bankTID).text.toString(),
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
}
