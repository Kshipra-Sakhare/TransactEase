package com.example.transact_ease.ui.activities

import android.content.Intent
import android.content.pm.PackageManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.viewReceipt.Headers
import com.example.transact_ease.data.model.viewReceipt.requestDetails
import com.example.transact_ease.data.model.viewReceipt.viewReceiptRequest
import com.example.transact_ease.data.model.viewReceipt.viewReceiptResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.AppConfig
import com.example.transact_ease.utils.LanguageUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class voidTransactionProcessing : AppCompatActivity() {

    val TAG = "TransactEase"
    private var paymentMode: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_void_transaction_processing)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val transactionId = intent.getStringExtra("transactionId") ?: "N/A"
        val transactionDateTime = intent.getStringExtra("transactionDateTime") ?: "N/A"

        Log.e(TAG, "Viewing Receipt for TID: $transactionId")
        Log.e(TAG, "Viewing Receipt for DateTime: $transactionDateTime")

        paymentMode = intent.getStringExtra("PAYMENT_MODE")

        when (paymentMode) {
            "IzzyPay SmartCard", "PaymentGateway" -> {
                val cardNumberLayout = findViewById<TableRow>(R.id.cardNumberLayout)
                cardNumberLayout.visibility = View.VISIBLE

                val AIDLayout = findViewById<TableRow>(R.id.AIDLayout)
                AIDLayout.visibility = View.VISIBLE

                val cardTypeLayout = findViewById<TableRow>(R.id.cardTypeLayout)
                cardTypeLayout.visibility = View.VISIBLE
            }
            "UPI" -> {
                val orderIDLayout= findViewById<TableRow>(R.id.orderIDLayout)
                orderIDLayout.visibility = View.GONE

                val UPIIDLayout = findViewById<TableRow>(R.id.UPIIDLayout)
                UPIIDLayout.visibility = View.VISIBLE
            }
        }
        getTransactionDetails(transactionId, transactionDateTime)

    }

    private fun getTransactionDetails(transactionId: String, transactionDateTime : String) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token.isNullOrEmpty()) {
            Toast.makeText(this, LanguageUtils.getString(this, "payment_success.user_not_authenticated"), Toast.LENGTH_SHORT).show()
            return
        }

        val request = viewReceiptRequest(
            headers = Headers("1", "CORP001", "1"),
            requestDetails = requestDetails("TransactionID", transactionId, "", "", "", "", transactionDateTime, transactionDateTime)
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

        if (paymentMode != "Cash" && paymentMode != "UPI") {
            findViewById<TableRow>(R.id.cardNumberLayout).visibility = View.VISIBLE
            findViewById<TableRow>(R.id.AIDLayout).visibility = View.VISIBLE
            findViewById<TableRow>(R.id.cardTypeLayout).visibility = View.VISIBLE
        }

        if (paymentMode == "UPI") {
            findViewById<TableRow>(R.id.orderIDLayout).visibility = View.GONE
            findViewById<TableRow>(R.id.UPIIDLayout).visibility = View.VISIBLE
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
            findViewById<TextView>(R.id.transactionType).text = txn.transactionMode
            findViewById<TextView>(R.id.serialNumber).text = txn.serialNumber
            findViewById<TextView>(R.id.MidText).text = txn.mid
            findViewById<TextView>(R.id.TidText).text = txn.tid
        }
    }

    fun onHomeButtonClicked(view: View) {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    fun voidTransactionButtonClicked(view: View) {
        if (paymentMode == "Card" || paymentMode == "UPI") {
            // Get transaction details needed for void
            val transactionId = findViewById<TextView>(R.id.trxnIdText).text.toString()
            val RRN = findViewById<TextView>(R.id.rrn).text.toString()

            Log.d(TAG, "Transaction ID: $transactionId")
            Log.d(TAG, "RNN: $RRN")

                val intent = Intent()
                intent.action = AppConfig.CUSTOM_ACTION // CUSTOM_ACTION

                // Set mandatory parameters
                intent.putExtra("package", AppConfig.PACKAGE_NAME) // PACKAGE_NAME
                intent.putExtra("actionId", AppConfig.VOID) // ActionID.VOID = 2
                intent.putExtra("action", AppConfig.ACTION)
                intent.putExtra("receipt", "YES")
                intent.putExtra("result_mode", true)
                intent.putExtra("transaction_id", transactionId)
                intent.putExtra("void_type", "2")
                intent.putExtra("void_info", RRN)

                // Launch the activity and wait for result
                voidTransactionLauncher.launch(intent)
        }
        else {

        }
    }

    // Create ActivityResultLauncher
    private val voidTransactionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult(),
        object : ActivityResultCallback<ActivityResult> {
            override fun onActivityResult(result: ActivityResult) {
                when (result.resultCode) {
                    -1 -> { // RESULT_OK
                        val data = result.data
                        Log.d(TAG, "Void Transaction Response: $data")
                        if (data != null) {
                            val respData = data.getStringExtra("resp_data") ?: ""
                            val message = data.getStringExtra("message") ?: ""

                            Log.d(TAG, "Response: $respData")
                            Log.d(TAG, "Response Message: $message")

                            Toast.makeText(
                                applicationContext,
                                "Result: $respData",
                                Toast.LENGTH_LONG
                            ).show()

                            try {
                                val jsonResponse = org.json.JSONObject(respData)
                                val responseCode = jsonResponse.optString("response_code", "")

                                if (responseCode == "00") {
                                    // Void successful
                                    Toast.makeText(this@voidTransactionProcessing, "Transaction voided successfully", Toast.LENGTH_SHORT).show()
                                    // Navigate back to dashboard
                                    startActivity(Intent(this@voidTransactionProcessing, DashboardActivity::class.java))
                                    finish()
                                } else {
                                    // Void failed
                                    Toast.makeText(this@voidTransactionProcessing, "Void failed: $message", Toast.LENGTH_SHORT).show()
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Error parsing response: ${e.message}")
                                Toast.makeText(applicationContext, "Error processing void response", Toast.LENGTH_LONG).show()
                            }
                        } else {
                            // No data received
                            Toast.makeText(applicationContext, "No response data received", Toast.LENGTH_LONG).show()
                        }
                    }
                    0 -> { // RESULT_CANCELED
                        Log.d(TAG, "Void transaction was canceled")
                        Toast.makeText(applicationContext, "Void operation canceled", Toast.LENGTH_LONG).show()
                    }
                    else -> {
                        Log.d(TAG, "Unknown void result code: ${result.resultCode}")
                        Toast.makeText(
                            applicationContext,
                            "Contact WLPAY APPLICATION",
                            Toast.LENGTH_LONG
                        ).show()
                    }
                }
            }
        }
    )

    // Helper function to check internet connection
    private fun isNetworkAvailable(): Boolean {
        val connectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val networkCapabilities = connectivityManager.activeNetwork ?: return false
        val actNw = connectivityManager.getNetworkCapabilities(networkCapabilities) ?: return false

        return actNw.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    // Helper function to check if WorldLine Pay app is installed
    private fun isWorldLinePayAppInstalled(): Boolean {
        return try {
            packageManager.getPackageInfo( "com.inapp.pay", PackageManager.GET_ACTIVITIES)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }
}