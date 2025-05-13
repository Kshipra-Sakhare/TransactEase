package com.example.transact_ease.ui.activities.payments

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
import com.example.transact_ease.data.model.Payment_Confirm.PaymentConfirmWrapper
import com.example.transact_ease.data.model.Payment_Confirm.TransactionConfirm
import com.example.transact_ease.data.model.Payment_Create.Headers
import com.example.transact_ease.data.model.Payment_Create.Party
import com.example.transact_ease.data.model.Payment_Create.PartyDetails
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateRequest
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateResponse
import com.example.transact_ease.data.model.Payment_Create.Transaction_Create
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.databinding.ActivityPaymentGatewayBinding
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.AppConfig
import com.example.transact_ease.utils.TransactionUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PaymentGateway : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentGatewayBinding
    private lateinit var amount: String
    private lateinit var requestId: String
    private lateinit var orderId: String
    private lateinit var invoiceId: String
    private var transactionId: String = ""
    private lateinit var transactionToken: String
    private var paymentMode: String?=""
    val TAG = "TransactEase"

    var paymentResultLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        StartActivityForResult(),
        object : ActivityResultCallback<ActivityResult> {
            override fun onActivityResult(result: ActivityResult) {
                when (result.resultCode) {
                    -1 -> { // RESULT_OK
                        val data = result.data
                        Log.d(TAG, "Payment Gateway Response:$data")
                        if (data != null) {
                            val respData = data.getStringExtra("resp_data") ?: ""
                            val message = data.getStringExtra("message") ?: ""

                            Log.d(TAG, "Response:$respData")
                            Log.d(TAG, "Response Message:$message")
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
                            val instrumentNumber = jsonResponse.optString("card_no", "")
                            val instrumentType = jsonResponse.optString("card_type", "")
                            val invoiceIDfromResponse = jsonResponse.optString("invoice", "")
                            val RRN = jsonResponse.optString("rrn", "")
                            val paymentAddInfo = respData

                            generateConfirmRequest(transactionId,amount.toDouble(),requestId,orderId,invoiceIDfromResponse,instrumentNumber,instrumentType, RRN, paymentAddInfo)
                        }
                        else{
                            navigateToFailure(transactionId, amount)
                        }
                    }
                    0 -> { // RESULT_CANCELED
                        Log.d(TAG, "Payment was canceled")
                        Toast.makeText(applicationContext, "Payment canceled", Toast.LENGTH_LONG).show()
                        navigateToFailure(transactionId, amount)
                    }
                    else -> {
                        Log.d(TAG, "Unknown payment result code: ${result.resultCode}")
                        Toast.makeText(
                            applicationContext,
                            "Contact WLPAY APPLICATION",
                            Toast.LENGTH_LONG
                        ).show()
                        navigateToFailure(transactionId, amount)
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
        paymentMode = intent.getStringExtra("PAYMENT_MODE")
        initiateWorldlinePayment(amount)
    }

    private fun initiateWorldlinePayment(amount: String) {
        if (!isNetworkConnected()) {
            Toast.makeText(this, "No internet connection available", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isAppInstalled(AppConfig.IS_PACKAGE_CHECK)) {
            Toast.makeText(this, "Please Install Worldline Pay Application", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            requestId = TransactionUtils.generateRequestId()
            orderId = TransactionUtils.generateOrderId()
            invoiceId = TransactionUtils.generateInvoiceId()

            val amountValue = amount.toDoubleOrNull() ?: 0.0
            if (amountValue <= 0) {
                Toast.makeText(this, "Invalid amount", Toast.LENGTH_SHORT).show()
                return
            }

            generateCreateRequest(requestId, orderId, invoiceId, amountValue)

            val intent = Intent().apply {
                action = AppConfig.CUSTOM_ACTION
                putExtra("package", AppConfig.PACKAGE_NAME)
                putExtra("amount", amount)
                putExtra("result_mode", true)
                putExtra("action", AppConfig.ACTION)
                putExtra("receipt", "NO")
                putExtra("actionId", AppConfig.SALE) // ActionID.SALE = 1
                putExtra("transaction_id", transactionId)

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

    private fun generateCreateRequest(requestId: String, orderId: String, invoiceId: String, amount: Double) {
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

        Log.d(TAG, "Amount: $amount")

        val request = PaymentCreateRequest(
            header = Headers(
                requestId = requestId,
                requestTime = currentDateTime.toString(),
                requestType = "CREATE",
                version = "1.0",
                channelId = 1,
                participantId = "CORP001",
                branchId = 0,
                mid = "030524100000069",
                tid = "DT56789",
                appID = "POS_APP_01",
                appVersion = "1.0.0",
                userId = email
            ),
            transaction = Transaction_Create(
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

        Log.d(TAG, "In Payment Gateway Sending Payment Create Request: $request")

        RetrofitClient.instance.generatePaymentCreateRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentCreateResponse> {
                override fun onResponse(call: Call<PaymentCreateResponse>, response: Response<PaymentCreateResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            Log.d(TAG, "In Payment Gateway Activity API Response: $it")
                            if (it.responseCode == "0") {
                                transactionToken = it.responseData.token
                                transactionId = it.responseData.transactionId
                                Log.d(TAG, "Transaction Initiated Successfully: $it")
                            } else {
                                Log.e(TAG, "Transaction Initiation Failed: $it")
                                Toast.makeText(
                                    applicationContext,
                                    "Failed to initiate payment",
                                    Toast.LENGTH_SHORT
                                ).show()
                                val intent = Intent(this@PaymentGateway, PaymentFailureActivity::class.java)
                                intent.putExtra("transactionAmount", amount)
                                startActivity(intent)
                                finish()
                            }
                        } ?: run {
                            Log.e("TRANSACTEASE", "Empty response body")
                            Toast.makeText(
                                applicationContext,
                                "Failed to initiate payment: Empty response",
                                Toast.LENGTH_SHORT
                            ).show()
                            val intent = Intent(this@PaymentGateway, PaymentFailureActivity::class.java)
                            intent.putExtra("transactionAmount", amount)
                            startActivity(intent)
                            finish()
                        }
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Unknown error"
                        Log.e("TRANSACTEASE", "Transaction Initiation Failed: $errorBody")
                        Toast.makeText(
                            applicationContext,
                            "Failed to initiate payment: ${response.message()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        val intent = Intent(this@PaymentGateway, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", amount)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e("TRANSACTEASE", "Transaction Initiation Failed: ${t.message}", t)
                    Toast.makeText(
                        applicationContext,
                        "Network error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                    val intent = Intent(this@PaymentGateway, PaymentFailureActivity::class.java)
                    intent.putExtra("transactionAmount", amount)
                    startActivity(intent)
                    finish()
                }
            })
    }

    private fun generateConfirmRequest(transactionId: String, amountPayable: Double, requestId: String, orderId: String, invoiceId: String, instrumentNumber: String?, instrumentType: String?,RRN: String?, paymentAddInfo:String?) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token == null) {
            Log.e("TRANSACTEASE", "JWT Token not found in SharedPreferences")
            Toast.makeText(this, "User Not Authenticated", Toast.LENGTH_SHORT).show()
            navigateToFailure(transactionId, amountPayable.toString())
            return
        } else {
            Log.d(TAG, "JWT Token: $token")
        }

        val currentDateTime = TransactionUtils.createTimestamp()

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
                paymentReferenceId = RRN.toString(),
                paymentDate = currentDateTime.toString(),
                paymentAddInfo = paymentAddInfo.toString(),
                responseCode = "0",
                responseMessage = "Payment Successful"
            )
        )

        Log.d(TAG, "Payment Confirm Request: $request")

        RetrofitClient.instance.generatePaymentConfirmRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentConfirmWrapper> {
                override fun onResponse(call: Call<PaymentConfirmWrapper>, response: Response<PaymentConfirmWrapper>) {
                    if (response.isSuccessful) {
                        Log.d(TAG, response.toString())

                        val wrapper = response.body()
                        val paymentResponse = wrapper?.result

                        paymentResponse?.let {
                            if (it.responseCode == "0") {
                                Log.d(TAG, "Payment Confirm Response: $response")
                                Log.d(TAG, "Payment is confirmed.")

                                val intent = Intent(this@PaymentGateway, PaymentSuccessActivity::class.java)
                                intent.putExtra("transactionAmount", amountPayable.toString())
                                intent.putExtra("transactionId", transactionId)
                                intent.putExtra("PAYMENT_MODE", paymentMode)
                                intent.putExtra("transactionDateTime", response.body()?.result?.responseData?.receiptDetails?.get(0)?.transactionDate)
                                startActivity(intent)
                                finish()
                            } else {
                                Log.e("TRANSACTEASE", "Payment confirmation failed with code: ${it.responseCode}")
                                navigateToFailure(transactionId, amountPayable.toString())
                            }
                        } ?: run {
                            Log.e("TRANSACTEASE", "Empty response result in confirmation")
                            navigateToFailure(transactionId, amountPayable.toString())
                        }
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Unknown error"
                        Log.d(TAG, "In Payment Response failed: Code ${response.code()}, Message: ${response.message()}, Error Body: $errorBody")
                        navigateToFailure(transactionId, amountPayable.toString())
                    }
                }

                override fun onFailure(call: Call<PaymentConfirmWrapper>, t: Throwable) {
                    Toast.makeText(this@PaymentGateway, "Failed", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "In Payment Processing: ${t.message}")
                    navigateToFailure(transactionId, amountPayable.toString())
                }
            })
    }

    private fun navigateToFailure(transactionId: String, amount: String) {
        val intent = Intent(this@PaymentGateway, PaymentFailureActivity::class.java)
        intent.putExtra("transactionAmount", amount)
        intent.putExtra("transactionId",transactionId)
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