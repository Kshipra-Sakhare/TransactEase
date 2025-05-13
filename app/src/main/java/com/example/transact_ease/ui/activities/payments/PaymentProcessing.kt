package com.example.transact_ease.ui.activities.payments

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Payment_Confirm.PaymentConfirmRequest
import com.example.transact_ease.data.model.Payment_Confirm.PaymentConfirmResponse
import com.example.transact_ease.data.model.Payment_Confirm.TransactionConfirm
import com.example.transact_ease.data.model.Payment_Confirm.Headers
import com.example.transact_ease.data.model.Payment_Confirm.PaymentConfirmWrapper
import com.example.transact_ease.data.model.Payment_Create.Party
import com.example.transact_ease.data.model.Payment_Create.PartyDetails
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateRequest
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateResponse
import com.example.transact_ease.data.model.Payment_Create.Transaction_Create
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.TransactionUtils
import com.example.transact_ease.utils.LanguageUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class PaymentProcessing : AppCompatActivity() {
    val TAG = "TransactEase"
    private lateinit var responseToken:String
    private var transactionId: String = ""
    private lateinit var requestId:String
    private lateinit var orderId:String
    private lateinit var invoiceId:String
    private var paymentMode: String = ""

    private lateinit var processingValidatingText: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment_processing)

        Log.d(TAG, "Payment Processing Started")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        applyTranslations()

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        processingValidatingText=findViewById(R.id.processingValidatingText)
        val amountText = findViewById<TextView>(R.id.amountText)

        val amountPayable = intent.getStringExtra("transactionAmount")?.toDoubleOrNull() ?: 0.0
        Log.d(TAG, "in paymentprocessing Received Amount: $amountPayable")
        amountText.text = "₹ %.2f".format(amountPayable)

        paymentMode = intent.getStringExtra("PAYMENT_MODE") ?: "N/A"
        Log.d(TAG, "in paymentprocessing Received PAYMENT_MODE: $paymentMode")

        requestId = TransactionUtils.generateRequestId()
        orderId = TransactionUtils.generateOrderId()
        invoiceId = TransactionUtils.generateInvoiceId()

        progressBar.visibility = View.VISIBLE

        when(paymentMode){
            "Cash"->{
                generateCreateRequest_CASH(requestId, orderId, invoiceId, amountPayable)
            }

            "IzzyPay SmartCard"->{
                generateCreateRequest_IZZYPAYSmartCard(requestId, orderId, invoiceId)
            }

            "IzzyPayQR"->{
                generateCreateRequest_IZZYPAYQR(requestId, orderId, invoiceId, amountPayable)
            }
        }
    }

    private fun generateCreateRequest_IZZYPAYQR(requestId: String, orderId: String, invoiceId: String, doubleAmount: Double) {
        processingValidatingText.text="Validating..."
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)
        if (token == null) {
            Log.e("PinInputScreen", "User not authenticated. JWT token missing.")
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "cash_activity.not_authenticated"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val userProfile = ResponseData.getFromPreferences(this)
        val email = userProfile?.email
        val currentDateTime = TransactionUtils.createTimestamp()

        if (doubleAmount <= 0) {
            Log.e(TAG, "Invalid transaction amount: $doubleAmount")
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "cash_activity.invalid_transaction_amount"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Log.d(TAG, "Amount: ${doubleAmount}")

        val request = PaymentCreateRequest(
            header = com.example.transact_ease.data.model.Payment_Create.Headers(
                requestId = requestId,
                requestTime = currentDateTime.toString(),
                requestType = "CREATE",
                version = "1.0",
                channelId = 1,
                participantId = "CORP001",
                branchId = 0,
                mid = "030524100000069",
                tid = "1943973U",
                appID = "POS_APP_01",
                appVersion = "1.0.0",
                userId = email.toString()
            ),
            transaction = Transaction_Create(
                transactionType = "PAYMENT",
                transactionMode = "IzzyPayQR",
                description = LanguageUtils.getString(this, "cash_activity.transaction_description"),
                instrumentNumber = "",
                instrumentType = "",
                instrumentPIN = "",
                debitCredit = "Debit",
                currency = "INR",
                transactionAmount = doubleAmount,
                chargeApplicable = false,
                chargeDescription = "",
                chargeAmount = 0.0,
                gst = "",
                gstAmount = 0.0,
                totalAmount = doubleAmount,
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

        Log.d(TAG, "In IzzyPayQR Activity Sending Payment Create Request: $request")

        RetrofitClient.instance.generatePaymentCreateRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentCreateResponse> {
                override fun onResponse(call: Call<PaymentCreateResponse>, response: Response<PaymentCreateResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            Log.d(TAG, "In IzzyPayQR Activity API Response: $it")
                            if (it.responseCode == "0") {
                                responseToken = it.responseData.token
                                transactionId = it.responseData.transactionId

                                val intent = Intent(this@PaymentProcessing, IzzyPay_QR::class.java)
                                intent.putExtra("paymentMode", "IzzyPayQR")
                                intent.putExtra("transactionAmount", doubleAmount.toString())
                                intent.putExtra("transactionId", transactionId)
                                intent.putExtra("transactionToken", responseToken)
                                startActivity(intent)
                                finish()
                            } else {
                                Log.e("TRANSACTEASE", "Transaction Failed: ${it}")
                                val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                                intent.putExtra("transactionAmount", doubleAmount.toString())
                                intent.putExtra("transactionId", transactionId)
                                startActivity(intent)
                                finish()
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("TRANSACTEASE", "Transaction Failed: $errorBody")
                        val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", doubleAmount.toString())
                        //intent.putExtra("transactionId", transactionId)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e("TRANSACTEASE", "Transaction Failed: ${t.message}", t)
                    Toast.makeText(
                        this@PaymentProcessing,
                        LanguageUtils.getString(this@PaymentProcessing, "cash_activity.network_error", t.message ?: "Unknown"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun applyTranslations() {
        findViewById<TextView>(R.id.appTitle).text = LanguageUtils.getString(this, "payment_processing.banner")
        findViewById<TextView>(R.id.tvTotalAmount).text = LanguageUtils.getString(this, "payment_processing.total_amount")
    }

    private fun generateCreateRequest_CASH(requestId: String, orderId: String, invoiceId: String, doubleAmount: Double) {
        processingValidatingText.text="Validating..."
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)
        if (token == null) {
            Log.e("PinInputScreen", "User not authenticated. JWT token missing.")
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "cash_activity.not_authenticated"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val userProfile = ResponseData.getFromPreferences(this)
        val email = userProfile?.email
        val currentDateTime = TransactionUtils.createTimestamp()

        if (doubleAmount <= 0) {
            Log.e(TAG, "Invalid transaction amount: $doubleAmount")
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "cash_activity.invalid_transaction_amount"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Log.d(TAG, "Amount: ${doubleAmount}")

        val request = PaymentCreateRequest(
            header = com.example.transact_ease.data.model.Payment_Create.Headers(
                requestId = requestId,
                requestTime = currentDateTime.toString(),
                requestType = "CREATE",
                version = "1.0",
                channelId = 1,
                participantId = "CORP001",
                branchId = 0,
                mid = "030524100000069",
                tid = "1943973U",
                appID = "POS_APP_01",
                appVersion = "1.0.0",
                userId = email.toString()
            ),
            transaction = Transaction_Create(
                transactionType = "PAYMENT",
                transactionMode = "Cash",
                description = LanguageUtils.getString(this, "cash_activity.transaction_description"),
                instrumentNumber = "",
                instrumentType = "",
                instrumentPIN = "",
                debitCredit = "Debit",
                currency = "INR",
                transactionAmount = doubleAmount,
                chargeApplicable = false,
                chargeDescription = "",
                chargeAmount = 0.0,
                gst = "",
                gstAmount = 0.0,
                totalAmount = doubleAmount,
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

        Log.d(TAG, "In Cash Activity Sending Payment Create Request: $request")

        RetrofitClient.instance.generatePaymentCreateRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentCreateResponse> {
                override fun onResponse(call: Call<PaymentCreateResponse>, response: Response<PaymentCreateResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            Log.d(TAG, "In Cash Activity API Response: $it")
                            if (it.responseCode == "0") {
                                responseToken = it.responseData.token
                                transactionId = it.responseData.transactionId
                                generateConfirmRequest(transactionId, doubleAmount, requestId, orderId, invoiceId, null, null)
                            } else {
                                Log.e("TRANSACTEASE", "Transaction Failed: ${it.responseCode}")
                                Log.e("TRANSACTEASE", "Transaction Failed: ${it.responseDesc}")
                                val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                                intent.putExtra("transactionAmount", doubleAmount.toString())
                                //intent.putExtra("transactionId", transactionId)
                                startActivity(intent)
                                finish()
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("TRANSACTEASE", "Transaction Failed: $errorBody")
                        val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", doubleAmount.toString())
                        //intent.putExtra("transactionId", transactionId)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e("TRANSACTEASE", "Transaction Failed: ${t.message}", t)
                    Toast.makeText(
                        this@PaymentProcessing,
                        LanguageUtils.getString(this@PaymentProcessing, "cash_activity.network_error", t.message ?: "Unknown"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun generateCreateRequest_IZZYPAYSmartCard(requestId: String, orderId: String, invoiceId: String) {
        processingValidatingText.text="Validating..."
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
        val amount = intent.getStringExtra("transactionAmount") ?: "0.0"
        val doubleAmount = amount.toDoubleOrNull() ?: 0.0

        // Ensure amount is valid before proceeding
        if (doubleAmount <= 0) {
            Log.e(TAG, "Invalid transaction amount: $doubleAmount")
            Toast.makeText(this, "Invalid transaction amount", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d(TAG, "Received Amount: $amount, Converted Amount: $doubleAmount")
        val PIN = intent.getStringExtra("PIN").toString()
        val instrument_number = intent.getStringExtra("instrumentNumber") ?: "N/A" // Get the amount from the received intent

        val request = PaymentCreateRequest(
            header = com.example.transact_ease.data.model.Payment_Create.Headers(
                requestId = requestId,
                requestTime = currentDateTime.toString(),
                requestType = "CREATE",
                version = "1.0",
                channelId = 1,
                participantId = "CORP001",
                branchId = 0,
                mid = "030524100000069",
                tid = "1943973U",
                appID = "POS_APP_01",
                appVersion = "1.0.0",
                userId = email.toString()
            ),
            transaction = Transaction_Create(
                transactionType = "PAYMENT",
                transactionMode = "IzzyPaySmartCard",
                description = "Transaction for payment",
                instrumentNumber = instrument_number,
                instrumentType = "IzzyPay SmartCard",
                instrumentPIN = PIN ,
                debitCredit = "Debit",
                currency = "INR",
                transactionAmount = doubleAmount,
                chargeApplicable = false,
                chargeDescription = "",
                chargeAmount = 0.0,
                gst = "",
                gstAmount = 0.0,
                totalAmount = doubleAmount,
                transactionStatus = "0",
                orderId = orderId,
                invoiceId = invoiceId
            ),
            partyDetails = PartyDetails(
                debit = Party(
                    partyType = "Customer",
                    walletId = "111124000000024",
                    walletAcNo = "111124000000024"
                ),
                credit = Party(
                    partyType = "Merchant",
                    walletId = "030524100000187",
                    walletAcNo = "030524100000187",
                    qrCode = "q030524100000187"
                )
            )
        )

        Log.d(TAG, "In PinInputScreen Sending Payment Create Request: $request")

        RetrofitClient.instance.generatePaymentCreateRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentCreateResponse> {
                override fun onResponse(call: Call<PaymentCreateResponse>, response: Response<PaymentCreateResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let {
                            Log.d(TAG, "API Response: $it")
                            if (it.responseCode == "0") {
                                responseToken = it.responseData.token
                                transactionId = it.responseData.transactionId
                                generateConfirmRequest(transactionId, doubleAmount, requestId, orderId, invoiceId, instrument_number, "IzzyPay SmartCard")
                            } else {
                                Log.e(TAG, "Transaction Failed : ${it}")

                                val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                                intent.putExtra("instrumentNumber",instrument_number)
                                intent.putExtra("transactionAmount", doubleAmount.toString())
                                intent.putExtra("transactionId", transactionId)
                                startActivity(intent)
                                finish()
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e(TAG, "Transaction Failed: $errorBody")
                        Log.d(TAG, "Instrument Number: ${instrument_number}")

                        //Toast.makeText(this@PinInputScreen, "Transaction Failed: $errorBody", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", doubleAmount.toString())
                        intent.putExtra("instrumentNumber", instrument_number)
                        //intent.putExtra("transactionId", transactionId)
                        startActivity(intent)
                        finish()

                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e(TAG, "Transaction Failed : ${t.message}", t)
                    val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                    intent.putExtra("transactionAmount", doubleAmount.toString())
                    //intent.putExtra("transactionId", transactionId)
                    intent.putExtra("instrumentNumber", instrument_number)
                    startActivity(intent)
                    finish()
                }
            })
    }
    
    private fun generateConfirmRequest(transactionId: String, amountPayable:Double, requestId:String, orderId: String, invoiceId: String, instrumentNumber:String?, instrumentType:String?) {
        processingValidatingText.text="Processing..."
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token == null) {
            Log.e("TRANSACTEASE", "JWT Token not found in SharedPreferences")
            Toast.makeText(this, LanguageUtils.getString(this, "payment_processing.user_not_authenticated"), Toast.LENGTH_SHORT).show()
            return
        } else {
            Log.d(TAG, "JWT Token: $token")
        }

        val currentDateTime = TransactionUtils.createTimestamp()

        val paymentReferenceId=TransactionUtils.generatePaymentReferenceId()

        val request = PaymentConfirmRequest(
            header = Headers(
                requestId = requestId,
                requestTime = currentDateTime.toString(),
                requestType = "CONFIRM",
                version = "1",
                channelId = "1"
            ),
            transaction = TransactionConfirm(
                token = responseToken,
                transactionId = transactionId,
                instrumentNumber = instrumentNumber.toString(),
                instrumentType = instrumentType.toString(),
                transactionStatus = "2",
                orderId = orderId,
                invoiceId = invoiceId,
                paymentReferenceId = paymentReferenceId,
                paymentDate = currentDateTime.toString(),
                paymentAddInfo = "payment details",
                responseCode = "0",
                responseMessage = LanguageUtils.getString(this, "payment_processing.payment_successful")
            )
        )

        Log.d(TAG,"Payment Confirm Request: $request")

        RetrofitClient.instance.generatePaymentConfirmRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentConfirmWrapper> {
                override fun onResponse(call: Call<PaymentConfirmWrapper>, response: Response<PaymentConfirmWrapper>) {
                    if (response.isSuccessful) {
                        Log.d(TAG, response.toString())

                        val wrapper = response.body()
                        val paymentResponse = wrapper?.result

                        Log.d(TAG, paymentResponse?.responseCode.toString())
                        Log.d(TAG, paymentResponse?.responseData.toString())
                        Log.d(TAG, paymentResponse?.responseDesc.toString())

                        paymentResponse?.let {
                            if (it.responseCode == "0") {
                                Log.d(TAG, "Payment Confirm Response: $wrapper")
                                Log.d(TAG, "Payment is confirmed.")

                                val intent = Intent(this@PaymentProcessing, PaymentSuccessActivity::class.java)
                                intent.putExtra("transactionAmount", amountPayable.toString())
                                intent.putExtra("transactionId", transactionId)
                                intent.putExtra("PAYMENT_MODE", paymentMode)
                                intent.putExtra("transactionDateTime", response.body()?.result?.responseData?.receiptDetails?.get(0)?.transactionDate)
                                startActivity(intent)
                                finish()
                            } else {
                                val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                                intent.putExtra("transactionAmount", amountPayable.toString())
                                intent.putExtra("transactionId", transactionId)
                                intent.putExtra("instrumentNumber", instrumentNumber)
                                startActivity(intent)
                                finish()
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string() ?: "Unknown error"
                        Log.d(TAG, "In Payment Response failed: Code ${response.code()}, Message: ${response.message()}, Error Body: $errorBody")
                        val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", amountPayable.toString())
                        intent.putExtra("transactionId", transactionId)
                        intent.putExtra("instrumentNumber", instrumentNumber)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentConfirmWrapper>, t: Throwable) {
                    Toast.makeText(this@PaymentProcessing, LanguageUtils.getString(this@PaymentProcessing, "payment_processing.payment_failed"), Toast.LENGTH_SHORT).show()
                    Log.d(TAG, "In Payment Processing "+t.message)
                    val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                    intent.putExtra("transactionAmount", amountPayable.toString())
                    intent.putExtra("transactionId", transactionId)
                    intent.putExtra("instrumentNumber", instrumentNumber)
                    startActivity(intent)
                    finish()
                }
            })
    }

    override fun onResume() {
        super.onResume()
        applyTranslations()
    }
}