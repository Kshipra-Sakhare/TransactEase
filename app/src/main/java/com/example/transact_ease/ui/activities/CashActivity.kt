package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.os.Handler
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Payment_Create.*
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.data.model.UserLogin.UserResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.TransactionUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import kotlin.random.Random

class CashActivity : AppCompatActivity() {

    private lateinit var proceedButton: Button
    private lateinit var languageManager: LanguageManager
    val TAG = "TransactEase"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cash)


        // Initialize language manager
        languageManager = LanguageManager(this)

        // Update UI with translated text
        updateUITexts()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        proceedButton = findViewById(R.id.proceedButton)
        proceedButton.isClickable = true

        // Get references to the views
        val amountPayableTextView = findViewById<TextView>(R.id.amount_payable)
        val amountEnteredEditText = findViewById<EditText>(R.id.amount_enter_by_recipient)
        val changeToReturnTextView = findViewById<TextView>(R.id.change_returned)
        val timerTextView = findViewById<TextView>(R.id.timer)

        // Retrieve the payable amount passed via intent
        val amountPayable = intent.getStringExtra("Amount")?.toDoubleOrNull() ?: 0.0
        amountPayableTextView.text = "₹ %.2f".format(amountPayable)

        // Add a TextWatcher to dynamically calculate the change
        amountEnteredEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val enteredAmount = s.toString().toDoubleOrNull() ?: 0.0
                val change = enteredAmount - amountPayable
                changeToReturnTextView.text = " %.2f".format(change)
            }
        })

        // Countdown Timer - Starts at 2 minutes (120,000ms) and decreases every second (1,000ms)
        val timer = object : CountDownTimer(120000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                timerTextView.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                timerTextView.text = "00:00"
                Toast.makeText(
                    this@CashActivity,
                    LanguageUtils.getString(this@CashActivity, "cash_activity.timer_expired"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        timer.start()
    }

    fun onSubmitButtonClicked(view: View) {
        try {
            val recipientAmountText = findViewById<EditText>(R.id.amount_enter_by_recipient)
            val payableAmountText = findViewById<TextView>(R.id.amount_payable)

            val recipientAmount = recipientAmountText.text.toString().trim()
            val payableAmount = payableAmountText.text.toString().trim().replace(Regex("[₹,]"), "")

            if (recipientAmount.isEmpty()) {
                Toast.makeText(
                    this,
                    LanguageUtils.getString(this, "cash_activity.empty_amount"),
                    Toast.LENGTH_SHORT
                ).show()
            } else if (payableAmount.isEmpty()) {
                Toast.makeText(
                    this,
                    LanguageUtils.getString(this, "cash_activity.no_payable_amount"),
                    Toast.LENGTH_SHORT
                ).show()
            } else {
                val recipientAmountValue = recipientAmount.toDoubleOrNull()
                val payableAmountValue = payableAmount.toDoubleOrNull()

                if (recipientAmountValue == null || payableAmountValue == null) {
                    Toast.makeText(
                        this,
                        LanguageUtils.getString(this, "cash_activity.invalid_amount"),
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (recipientAmountValue >= payableAmountValue) {
                    proceedButton.isClickable = false
                    Log.d(TAG, "Proceed button clicked, starting PaymentProcessing: $recipientAmountValue")
                    val transactionId = TransactionUtils.generateTransactionId()
                    val requestId = TransactionUtils.generateRequestId()
                    val orderId = TransactionUtils.generateOrderId()
                    val invoiceId = TransactionUtils.generateInvoiceId()
                    val intent = Intent(this@CashActivity,Validation::class.java)
                    intent.putExtra("transactionAmount", payableAmountValue.toString())
                    startActivity(intent)
                    finish()
//                    generateCreateRequest(transactionId, requestId, orderId, invoiceId, payableAmountValue)
                } else {
                    Toast.makeText(
                        this,
                        LanguageUtils.getString(this, "cash_activity.insufficient_amount"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, e.toString())
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "cash_activity.error", e.message ?: "Unknown"),
                Toast.LENGTH_SHORT
            ).show()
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
                                    val intent = Intent(this@CashActivity, PaymentProcessing::class.java)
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
                                val intent = Intent(this@CashActivity, PaymentFailureActivity::class.java)
                                intent.putExtra("transactionAmount", doubleAmount.toString())
                                intent.putExtra("transactionId", transactionId)
                                startActivity(intent)
                                finish()
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e("TRANSACTEASE", "Transaction Failed: $errorBody")
                        val intent = Intent(this@CashActivity, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", doubleAmount.toString())
                        intent.putExtra("transactionId", transactionId)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e("TRANSACTEASE", "Transaction Failed: ${t.message}", t)
                    Toast.makeText(
                        this@CashActivity,
                        LanguageUtils.getString(this@CashActivity, "cash_activity.network_error", t.message ?: "Unknown"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this, DashboardActivity::class.java))
    }

    private fun updateUITexts() {
        findViewById<TextView>(R.id.paying_cash).text =
            LanguageUtils.getString(this, "cash_activity.paying_cash")
        findViewById<TextView>(R.id.amount_payable_by_customer).text =
            LanguageUtils.getString(this, "cash_activity.amount_payable_label")
        findViewById<TextView>(R.id.amount_paid_by_customer).text =
            LanguageUtils.getString(this, "cash_activity.amount_paid_label")
        findViewById<EditText>(R.id.amount_enter_by_recipient).hint =
            LanguageUtils.getString(this, "cash_activity.enter_amount_hint")
        findViewById<TextView>(R.id.change_to_be_returned).text =
            LanguageUtils.getString(this, "cash_activity.change_returned_label")
        findViewById<Button>(R.id.proceedButton).text =
            LanguageUtils.getString(this, "cash_activity.proceed")
    }
}