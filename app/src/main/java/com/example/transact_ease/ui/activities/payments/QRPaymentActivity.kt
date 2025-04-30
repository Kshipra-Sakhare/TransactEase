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
import com.example.transact_ease.R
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
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.TransactionUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class QRPaymentActivity : AppCompatActivity() {

    private val PACKAGE_NAME = "com.example.transact_ease"
    private val CUSTOM_ACTION = "com.example.menusample.INAPPACTION"
    private val IS_PACKAGE_CHECK = "com.example.menusample"
    private lateinit var amount: String
    private lateinit var requestId: String
    private lateinit var orderId: String
    private lateinit var invoiceId: String
    private var transactionId: String = ""
    private lateinit var transactionToken: String
    val TAG = "TransactEase"

    // Define ActionID values as constants
    private object ActionID {
        const val QR_SALE_UPI = 133
    }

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
                            Log.d(TAG,"Response$ message")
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
                            val invoiceIDfromResponse = jsonResponse.optString("invoice", "")
                            val paymentAddInfo = respData

                            generateConfirmRequest(transactionId,amount.toDouble(),requestId,orderId,invoiceIDfromResponse,null,null, paymentAddInfo)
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
        setContentView(R.layout.activity_qrpayment2)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        amount = intent.getStringExtra("Amount").toString()
        goUPI(amount)
    }

    private fun goUPI(amount: String) {
        if (!isNetworkConnected()) {
            Toast.makeText(this, "No internet connection available", Toast.LENGTH_SHORT).show()
            return
        }

        if (!isAppInstalled(IS_PACKAGE_CHECK)) {
            Toast.makeText(this, "Please Install WLPAY Application", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            requestId = TransactionUtils.generateRequestId()
            orderId = TransactionUtils.generateOrderId()
            invoiceId = TransactionUtils.generateInvoiceId()

            generateCreateRequest(requestId, orderId, invoiceId, amount.toDoubleOrNull() ?: 0.0)

            val intent = Intent().apply {
                action = CUSTOM_ACTION
                putExtra("package", PACKAGE_NAME)
                putExtra("amount", amount)
                putExtra("result_mode", true)
                putExtra("action", "inApp")
                putExtra("receipt", "NO")
                putExtra("actionId", ActionID.QR_SALE_UPI) // ActionID.QR_SALE_UPI = 133
                putExtra("transaction_id", transactionId)

                // Optional parameters
                putExtra("udf1", "Value1")
                putExtra("udf2", "Value2")
                putExtra("udf3", "Value3")
                putExtra("udf4", "Value4")
                putExtra("udf5", "Value5")
                putExtra("udf6", "Value6")
                putExtra("result_code", 600)
            }

            paymentResultLauncher.launch(intent)
        } catch (e: Exception) {
            Log.e(TAG, "UPI Payment Error: ${e.message}")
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
            Log.e(TAG, "User not authenticated. JWT token missing.")
            Toast.makeText(this, "User Not Authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val userProfile = ResponseData.getFromPreferences(this)
        val email = userProfile?.email
        val currentDateTime = TransactionUtils.createTimestamp()

        // Ensure amount is valid before proceeding
        if (amount <= 0) {
            Log.e(TAG, "Invalid transaction amount: $amount")
            Toast.makeText(this, "Invalid transaction amount", Toast.LENGTH_SHORT).show()
            return
        }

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
                userId = email.toString()
            ),
            transaction = Transaction_Create(
                transactionType = "PAYMENT",
                transactionMode = "UPI", // Changed to UPI for QR code payments
                description = "UPI Transaction payment",
                instrumentNumber = "",
                instrumentType = "UPI",
                instrumentPIN = "",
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

        Log.d(TAG, "In QRPayment Sending Payment Create Request: $request")

        RetrofitClient.instance.generatePaymentCreateRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentCreateResponse> {
                override fun onResponse(call: Call<PaymentCreateResponse>, response: Response<PaymentCreateResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            Log.d(TAG, "In QRPayment Activity API Response: $it")
                            if (it.responseCode == "0") {
                                transactionToken = it.responseData.token
                                transactionId = it.responseData.transactionId
                                Log.e(TAG, "Transaction Successful: ${it}")
                            } else {
                                Log.e(TAG, "Transaction Failed: ${it}")
                                val intent = Intent(this@QRPaymentActivity, PaymentFailureActivity::class.java)
                                intent.putExtra("transactionAmount", amount)
                                startActivity(intent)
                                finish()
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e(TAG, "Transaction Failed: $errorBody")
                        val intent = Intent(this@QRPaymentActivity, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", amount)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e(TAG, "Transaction Failed: ${t.message}", t)
                    val intent = Intent(this@QRPaymentActivity, PaymentFailureActivity::class.java)
                    intent.putExtra("transactionAmount", amount)
                    startActivity(intent)
                    finish()
                }
            })
    }

    private fun generateConfirmRequest(transactionId: String, amountPayable: Double, requestId: String, orderId: String, invoiceId: String, instrumentNumber: String?, instrumentType: String?,paymentAddInfo:String?) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token == null) {
            Log.e(TAG, "JWT Token not found in SharedPreferences")
            Toast.makeText(this, "User Not Authenticated", Toast.LENGTH_SHORT).show()
            return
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
                instrumentNumber = instrumentNumber.toString(),
                instrumentType = instrumentType.toString(),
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

        Log.d(TAG, "UPI Payment Confirm Request: $request")

        RetrofitClient.instance.generatePaymentConfirmRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentConfirmWrapper> {
                override fun onResponse(call: Call<PaymentConfirmWrapper>, response: Response<PaymentConfirmWrapper>) {
                    if (response.isSuccessful) {
                        val wrapper = response.body()
                        val paymentResponse = wrapper?.result

                        paymentResponse?.let {
                            if (it.responseCode == "0") {
                                Log.d(TAG, "UPI Payment Confirm Response: $response")
                                Log.d(TAG, "UPI Payment is confirmed.")

                                val intent = Intent(this@QRPaymentActivity, PaymentSuccessActivity::class.java)
                                intent.putExtra("transactionAmount", amountPayable.toString())
                                intent.putExtra("transactionId", transactionId)
                                startActivity(intent)
                                finish()
                            } else {
                                val intent = Intent(this@QRPaymentActivity, PaymentFailureActivity::class.java)
                                intent.putExtra("transactionAmount", amountPayable.toString())
                                intent.putExtra("transactionId", transactionId)
                                startActivity(intent)
                                finish()
                            }
                        } ?: run {
                            Log.e("TRANSACTEASE", "Empty response result in UPI confirmation")
                            val intent = Intent(this@QRPaymentActivity, PaymentFailureActivity::class.java)
                            intent.putExtra("transactionAmount", amountPayable.toString())
                            intent.putExtra("transactionId", transactionId)
                            startActivity(intent)
                            finish()
                        }
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Unknown error"
                        Log.d(TAG, "UPI Payment Response failed: Code ${response.code()}, Message: ${response.message()}, Error Body: $errorBody")
                        val intent = Intent(this@QRPaymentActivity, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", amountPayable.toString())
                        intent.putExtra("transactionId", transactionId)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentConfirmWrapper>, t: Throwable) {
                    Toast.makeText(this@QRPaymentActivity, "Failed", Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "In UPI Payment Processing "+t.message)
                    val intent = Intent(this@QRPaymentActivity, PaymentFailureActivity::class.java)
                    intent.putExtra("transactionAmount", amountPayable.toString())
                    intent.putExtra("transactionId", transactionId)
                    startActivity(intent)
                    finish()
                }
            })
    }

    private fun isNetworkConnected(): Boolean {
        val connectivityManager = getSystemService(CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false
        return capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)
    }

    private fun navigateToFailure(transactionId: String, amount: String) {
        val intent = Intent(this@QRPaymentActivity, PaymentFailureActivity::class.java)
        intent.putExtra("transactionAmount", amount)
        intent.putExtra("transactionId", transactionId)
        startActivity(intent)
        finish()
    }
}
