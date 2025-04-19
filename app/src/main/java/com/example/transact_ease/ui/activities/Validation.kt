package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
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
import com.example.transact_ease.data.model.Payment_Create.Headers
import com.example.transact_ease.data.model.Payment_Create.Party
import com.example.transact_ease.data.model.Payment_Create.PartyDetails
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateRequest
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateResponse
import com.example.transact_ease.data.model.Payment_Create.Transaction_Create
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.TransactionUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class Validation : AppCompatActivity() {

    val TAG = "TransactEase"
    private lateinit var amountText: TextView
    private lateinit var paymentMode: TextView


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_validation)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        amountText = findViewById(R.id.amountText)
        paymentMode = findViewById(R.id.Payment_mode_v)
        paymentMode.text = intent.getStringExtra("paymentMode")
        amountText.text = intent.getStringExtra("transactionAmount")


        progressBar.visibility = View.VISIBLE

        val transactionId = TransactionUtils.generateTransactionId()
        val requestId = TransactionUtils.generateRequestId()
        val orderId = TransactionUtils.generateOrderId()
        val invoiceId = TransactionUtils.generateInvoiceId()
        val payableAmountValue = intent.getStringExtra("transactionAmount")?:"N/A"
        val payableAmount = payableAmountValue.toDoubleOrNull()
        if (payableAmount != null) {
            generateCreateRequest(transactionId, requestId, orderId, invoiceId, payableAmount)
        }
    }

    private fun generateCreateRequest(transactionId: String, requestId: String, orderId: String, invoiceId: String, doubleAmount: Double) {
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
            Log.e("CashActivity", "Invalid transaction amount: $doubleAmount")
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "cash_activity.invalid_transaction_amount"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        Log.d(TAG, "Amount: ${doubleAmount}")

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
                transactionId = transactionId,
                transactionDate = currentDateTime.toString(),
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
                                val responseToken = it.responseData.token
                                val handler = Handler(mainLooper)
                                handler.postDelayed({
                                    val intent = Intent(this@Validation, PaymentProcessing::class.java)
                                    intent.putExtra("transactionAmount", doubleAmount.toString())
                                    intent.putExtra("transactionId", it.responseData.transactionId)
                                    intent.putExtra("requestId", requestId)
                                    intent.putExtra("orderId", orderId)
                                    intent.putExtra("invoiceId", orderId)
                                    intent.putExtra("responseToken", responseToken)
                                    intent.putExtra("PAYMENT_MODE", "Cash")
                                    startActivity(intent)
                                    finish()
                                }, 2000)
                            } else {
                                Log.e("TRANSACTEASE", "Transaction Failed: ${it}")
                                val intent = Intent(this@Validation, PaymentFailureActivity::class.java)
                                intent.putExtra("transactionAmount", doubleAmount.toString())
                                intent.putExtra("transactionId", transactionId)
                                startActivity(intent)
                                finish()
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("TRANSACTEASE", "Transaction Failed: $errorBody")
                        val intent = Intent(this@Validation, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", doubleAmount.toString())
                        intent.putExtra("transactionId", transactionId)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e("TRANSACTEASE", "Transaction Failed: ${t.message}", t)
                    Toast.makeText(
                        this@Validation,
                        LanguageUtils.getString(this@Validation, "cash_activity.network_error", t.message ?: "Unknown"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }
}