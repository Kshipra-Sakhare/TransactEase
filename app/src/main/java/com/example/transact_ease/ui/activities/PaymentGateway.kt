package com.example.transact_ease.ui.activities

import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResult
import androidx.activity.result.ActivityResultCallback
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.data.model.Payment_Confirm.PaymentConfirmRequest
import com.example.transact_ease.data.model.Payment_Confirm.PaymentConfirmResponse
import com.example.transact_ease.data.model.Payment_Confirm.TransactionConfirm
import com.example.transact_ease.data.model.Payment_Create.Headers
import com.example.transact_ease.data.model.Payment_Create.Party
import com.example.transact_ease.data.model.Payment_Create.PartyDetails
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateRequest
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateResponse
import com.example.transact_ease.data.model.Payment_Create.Transaction_Create
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.data.model.UserLogin.UserResponse
import com.example.transact_ease.databinding.ActivityPaymentGatewayBinding
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.PaymentGatewayUtils
import com.example.transact_ease.utils.TransactionUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PaymentGateway : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentGatewayBinding
    private val PACKAGE_NAME = "com.example.transact_ease"
    private val CUSTOM_ACTION = "com.example.menusample.INAPPACTION"
    private val IS_PACKAGE_CHECK = "com.example.menusample"
    private lateinit var amount: String
    private lateinit var requestId: String
    private lateinit var orderId: String
    private lateinit var invoiceId: String
    private lateinit var transactionID: String
    private lateinit var transactionToken: String

    var paymentResultLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        StartActivityForResult(),
        object : ActivityResultCallback<ActivityResult> {
            override fun onActivityResult(result: ActivityResult) {
                when (result.resultCode) {
                    -1 -> { // RESULT_OK
                        val data = result.data
                        if (data != null) {
                            val respData = data.getStringExtra("resp_data") ?: ""
                            val message = data.getStringExtra("message") ?: ""

                            Log.d("Response", respData)
                            Log.d("Response", message)
                            Toast.makeText(
                                applicationContext,
                                "Result: $respData",
                                Toast.LENGTH_LONG
                            ).show()
                            Toast.makeText(
                                applicationContext,
                                "Result: $message",
                                Toast.LENGTH_LONG
                            ).show()

                            val jsonResponse = org.json.JSONObject(respData)

                            // Extract needed fields from JSON
                            val transactionIdFromResponse = jsonResponse.optString("transaction_id", "")
                            val instrumentNumber = jsonResponse.optString("card_no", "")
                            val instrumentType = jsonResponse.optString("card_type", "")
                            val invoiceIDfromResponse = jsonResponse.optString("invoice", "")
                            //val paymentDate = jsonResponse.optString("in_app_date_time","")
                            val paymentAddInfo = respData

                            generateConfirmRequest(transactionIdFromResponse,amount.toDouble(),requestId,orderId,invoiceIDfromResponse,instrumentNumber,instrumentType, paymentAddInfo)
                        }
                        else{
                            navigateToFailure(transactionID, amount)
                        }
                    }
                    0 -> { // RESULT_CANCELED
                        Log.d("TRANSACTEASE", "Payment was canceled")
                        Toast.makeText(applicationContext, "Payment canceled", Toast.LENGTH_LONG).show()
                        navigateToFailure(transactionID, amount)
                    }
                    else -> {
                        Log.d("TRANSACTEASE", "Unknown payment result code: ${result.resultCode}")
                        Toast.makeText(
                            applicationContext,
                            "Contact WLPAY APPLICATION",
                            Toast.LENGTH_LONG
                        ).show()
                        navigateToFailure(transactionID, amount)
                    }
                }
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityPaymentGatewayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        amount = intent.getStringExtra("Amount") ?: "0.0"
        initiateWorldlinePayment(amount)
    }

    private fun initiateWorldlinePayment(amount: String) {
        if (!isNetworkConnected()) {
            Toast.makeText(this, "No internet connection available", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isAppInstalled(IS_PACKAGE_CHECK)) {
            Toast.makeText(this, "Please Install Worldline Pay Application", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            transactionID = PaymentGatewayUtils.getTransactionId()
            requestId = TransactionUtils.generateRequestId()
            orderId = TransactionUtils.generateOrderId()
            invoiceId = TransactionUtils.generateInvoiceId()

            val amountValue = amount.toDoubleOrNull() ?: 0.0
            if (amountValue <= 0) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
                return
            }

            generateCreateRequest(transactionID, requestId, orderId, invoiceId, amountValue)

            val intent = Intent().apply {
                action = CUSTOM_ACTION
                putExtra("package", PACKAGE_NAME)
                putExtra("amount", amount)
                putExtra("result_mode", true)
                putExtra("action", "inApp")
                putExtra("receipt", "NO")
                putExtra("actionId", 1) // ActionID.SALE = 1
                putExtra("transaction_id", transactionID)

                // Optional parameters
                putExtra("udf1", "user defined value 1")
                putExtra("udf2", "user defined value 2")
                putExtra("udf3", "user defined value 3")
                putExtra("result_code", 600)
            }

            paymentResultLauncher.launch(intent)
        } catch (e: Exception) {
            Log.e("PaymentDebug", "Worldline Payment Error: ${e.message}")
            Toast.makeText(this, "Error launching payment: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun isAppInstalled(packageName: String): Boolean =
        try {
            packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: Exception) {
            false
        }

    private fun generateCreateRequest(transactionId: String, requestId: String, orderId: String, invoiceId: String, amount: Double) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)
        if (token == null) {
            Log.e("Payment Gateway", "User not authenticated. JWT token missing.")
            Toast.makeText(this, "User Not Authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val userProfile = ResponseData.getFromPreferences(this)
        val email = userProfile?.email ?: ""
        val currentDateTime = TransactionUtils.createTimestamp()

        // Ensure amount is valid before proceeding
        if (amount <= 0) {
            Log.e("PaymentGatewayActivity", "Invalid transaction amount: $amount")
            Toast.makeText(this, "Invalid transaction amount", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d("DEBUG", "Amount: $amount")

        val request = PaymentCreateRequest(
            header = Headers(
                requestId = requestId,
                requestTime = currentDateTime.toString(),
                requestType = "CREATE",
                version = "1.0",
                channelId = "1",
                participantId = "CORP001",
                branchId = "",
                mid = "030524100000069",
                tid = "DT56789",
                appID = "POS_APP_01",
                appVersion = "1.0.0",
                userId = email
            ),
            transaction = Transaction_Create(
                transactionId = transactionId,
                transactionDate = currentDateTime.toString(),
                transactionType = "PAYMENT",
                transactionMode = "Card",
                description = "Transaction for payment",
                instrumentNumber = "",
                instrumentType = "Debit/Credit Card",
                instrumentPIN = "" ,
                debitCredit = "Debit",
                currency = "INR",
                transactionAmount = amount,
                chargeApplicable = false,
                chargeDescription = "",
                chargeAmount = 0.0,
                gst = "",
                gstAmount = 0.0,
                totalAmount = amount,
                transactionStatus = "0",
                orderId = orderId,
                invoiceId = invoiceId
            ),
            partyDetails = PartyDetails(
                debit = Party(
                    partyType = "Customer",
                    walletId = "",
                    walletAcNo = ""
                ),
                credit = Party(
                    partyType = "Merchant",
                    walletId = "030524100000187",
                    walletAcNo = "",
                    qrCode = ""
                )
            )
        )

        Log.d("TRANSACTEASE", "In Payment Gateway Sending Payment Create Request: $request")

        RetrofitClient.instance.generatePaymentCreateRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentCreateResponse> {
                override fun onResponse(call: Call<PaymentCreateResponse>, response: Response<PaymentCreateResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            Log.d("TRANSACTEASE", "In Payment Gateway Activity API Response: $it")
                            if (it.responseCode == "0") {
                                transactionToken = it.responseData.token
                                Log.d("TRANSACTEASE", "Transaction Initiated Successfully: $it")
                            } else {
                                Log.e("TRANSACTEASE", "Transaction Initiation Failed: $it")
                                Toast.makeText(
                                    applicationContext,
                                    "Failed to initiate payment",
                                    Toast.LENGTH_SHORT
                                ).show()
                                navigateToFailure(transactionId, amount.toString())
                            }
                        } ?: run {
                            Log.e("TRANSACTEASE", "Empty response body")
                            Toast.makeText(
                                applicationContext,
                                "Failed to initiate payment: Empty response",
                                Toast.LENGTH_SHORT
                            ).show()
                            navigateToFailure(transactionId, amount.toString())
                        }
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Unknown error"
                        Log.e("TRANSACTEASE", "Transaction Initiation Failed: $errorBody")
                        Toast.makeText(
                            applicationContext,
                            "Failed to initiate payment: ${response.message()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        navigateToFailure(transactionId, amount.toString())
                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e("TRANSACTEASE", "Transaction Initiation Failed: ${t.message}", t)
                    Toast.makeText(
                        applicationContext,
                        "Network error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    navigateToFailure(transactionId, amount.toString())
                }
            })
    }

    private fun generateConfirmRequest(transactionId: String, amountPayable: Double, requestId: String, orderId: String, invoiceId: String, instrumentNumber: String?, instrumentType: String?,paymentAddInfo:String?) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token == null) {
            Log.e("TRANSACTEASE", "JWT Token not found in SharedPreferences")
            Toast.makeText(this, "User Not Authenticated", Toast.LENGTH_SHORT).show()
            navigateToFailure(transactionId, amountPayable.toString())
            return
        } else {
            Log.d("TRANSACTEASE", "JWT Token: $token")
        }

        val currentDateTime = TransactionUtils.createTimestamp()
        val paymentReferenceId = TransactionUtils.generatePaymentReferenceId()

        val request = PaymentConfirmRequest(
            header = com.example.transact_ease.data.model.Payment_Confirm.Headers(
                requestId = requestId,
                requestTime = currentDateTime.toString(),
                requestType = "CONFIRM",
                version = "1",
                channelId = "1"
            ),
            transaction = TransactionConfirm(
                token = transactionToken,
                transactionId = transactionId,
                instrumentNumber = instrumentNumber ?: "",
                instrumentType = instrumentType ?: "Card",
                transactionStatus = "2",
                orderId = orderId,
                invoiceId = invoiceId,
                paymentReferenceId = paymentReferenceId,
                paymentDate = currentDateTime.toString(),
                paymentAddInfo = paymentAddInfo.toString(),
                responseCode = "0",
                responseMessage = "Payment Successful"
            )
        )

        Log.d("TRANSACTEASE", "Payment Confirm Request: $request")

        RetrofitClient.instance.generatePaymentConfirmRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentConfirmResponse> {
                override fun onResponse(call: Call<PaymentConfirmResponse>, response: Response<PaymentConfirmResponse>) {
                    if (response.isSuccessful) {
                        Log.d("TRANSACTEASE", response.toString())
                        response.body()?.let {
                            if (it.responseCode == "0") {
                                Log.d("TRANSACTEASE", "Payment Confirm Response: $response")
                                Log.d("Payment Confirm", "Payment is confirmed.")

                                val intent = Intent(this@PaymentGateway, PaymentSuccessActivity::class.java)
                                intent.putExtra("transactionAmount", amountPayable.toString())
                                intent.putExtra("transactionId", transactionId)
                                startActivity(intent)
                                finish()
                            } else {
                                Log.e("TRANSACTEASE", "Payment confirmation failed with code: ${it.responseCode}")
                                navigateToFailure(transactionId, amountPayable.toString())
                            }
                        } ?: run {
                            Log.e("TRANSACTEASE", "Empty response body in confirmation")
                            navigateToFailure(transactionId, amountPayable.toString())
                        }
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Unknown error"
                        Log.d("TRANSACTEASE", "In Payment Response failed: Code ${response.code()}, Message: ${response.message()}, Error Body: $errorBody")
                        navigateToFailure(transactionId, amountPayable.toString())
                    }
                }

                override fun onFailure(call: Call<PaymentConfirmResponse>, t: Throwable) {
                    Toast.makeText(this@PaymentGateway, "Failed", Toast.LENGTH_SHORT).show()
                    Log.d("TRANSACTEASE", "In Payment Processing: ${t.message}")
                    navigateToFailure(transactionId, amountPayable.toString())
                }
            })
    }

    private fun navigateToFailure(transactionId: String, amount: String) {
        val intent = Intent(this@PaymentGateway, PaymentFailureActivity::class.java)
        intent.putExtra("transactionAmount", amount)
        intent.putExtra("transactionId", transactionId)
        startActivity(intent)
        finish()
    }

    private fun isNetworkConnected(): Boolean {
        val connectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }
}