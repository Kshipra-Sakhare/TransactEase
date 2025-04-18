package com.example.transact_ease.ui.activities

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.text.InputType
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
import com.example.transact_ease.data.model.UserLogin.UserResponse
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
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.random.Random

class PinInputScreen : AppCompatActivity() {
    val TAG = "TransactEase"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pin_input_screen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val PIN = findViewById<EditText>(R.id.PIN)
        PIN.setRawInputType(Configuration.KEYBOARD_12KEY or InputType.TYPE_NUMBER_FLAG_DECIMAL)

        val buttonIds = listOf(
            R.id.zero, R.id.one, R.id.two, R.id.three, R.id.four, R.id.five,
            R.id.six, R.id.seven, R.id.eight, R.id.nine
        )

        fun appendNumber(number: String) {
            val currentText = StringBuilder(PIN.text.toString())
            currentText.append(number)
            PIN.setText(currentText.toString())
            PIN.setSelection(PIN.text.length)
        }

        for (i in buttonIds.indices) {
            val button = findViewById<Button>(buttonIds[i])
            button.setOnClickListener {
                appendNumber(i.toString())
            }
        }

        val cancel = findViewById<Button>(R.id.cancel)
        cancel.setOnClickListener {
            val currentText = PIN.text.toString()
            if (currentText.isNotEmpty()) {
                PIN.setText(currentText.substring(0, currentText.length - 1))
                PIN.setSelection(PIN.text.length)
            }
        }

        val pis = findViewById<TextView>(R.id.amount_pis)
        val amount = intent.getStringExtra("transactionAmount") ?:"N/A"
        pis.text = amount


    }

    fun onProceedButtonClicked(view: View) {
        val transactionId = TransactionUtils.generateTransactionId()
        val requestId = TransactionUtils.generateRequestId()
        val orderId = TransactionUtils.generateOrderId()
        val invoiceId = TransactionUtils.generateInvoiceId()
        val amount = intent.getStringExtra("transactionAmount")?:"N/A"
        val intent = Intent(this@PinInputScreen,Validation::class.java)
        intent.putExtra("transactionAmount", amount)
        startActivity(intent)
        finish()
//        generateCreateRequest(transactionId,requestId, orderId, invoiceId)
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this@PinInputScreen, Select_Payment_Option::class.java))
        finish()
    }

    private fun generateCreateRequest(transactionId: String, requestId: String, orderId: String, invoiceId: String) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)
        if (token == null) {
            Log.e(TAG, "User not authenticated. JWT token missing.")
            Toast.makeText(this, "User Not Authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val userProfile = ResponseData.getFromPreferences(this)
        val email = userProfile?.email
        val currentDateTime = Instant.now().atOffset(ZoneOffset.UTC)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss.SSSSSSS'Z'"))

        val amount = intent.getStringExtra("transactionAmount") ?: "0.0"
        val doubleAmount = amount.toDoubleOrNull() ?: 0.0

        // Ensure amount is valid before proceeding
        if (doubleAmount <= 0) {
            Log.e(TAG, "Invalid transaction amount: $doubleAmount")
            Toast.makeText(this, "Invalid transaction amount", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d(TAG, "Received Amount: $amount, Converted Amount: $doubleAmount")
        val PIN = findViewById<EditText>(R.id.PIN).text.toString()
        val instrument_number = intent.getStringExtra("instrumentNumber") ?: "N/A" // Get the amount from the received intent

        val request = PaymentCreateRequest(
            header = Headers(
                requestId = requestId,
                requestTime = currentDateTime,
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
                transactionDate = currentDateTime,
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
                            Log.d(TAG, " in pininputscreen API Response: $it")
                            if (it.responseCode == "0") {
                                val responseToken = it.responseData.token
                                //Toast.makeText(this@PinInputScreen, "Transaction Successful", Toast.LENGTH_SHORT).show()

                                // Delay the navigation by 2 seconds
                                val handler = Handler(mainLooper)
                                handler.postDelayed({
                                    val intent = Intent(this@PinInputScreen, PaymentProcessing::class.java)
                                    intent.putExtra("transactionAmount", doubleAmount.toString())
                                    intent.putExtra("instrumentNumber", instrument_number)
                                    intent.putExtra("transactionId", it.responseData.transactionId)
                                    intent.putExtra("requestId", requestId)
                                    intent.putExtra("orderId", orderId)
                                    intent.putExtra("invoiceId", orderId)
                                    intent.putExtra("responseToken", responseToken)
                                    intent.putExtra("PAYMENT_MODE","IzzyPay SmartCard")
                                    startActivity(intent)
                                    finish()

                                }, 2000) // 2000 milliseconds = 2 seconds
                            } else {
                                Log.e(TAG, "Transaction Failed in pininputscreen: ${it}")
                                //Toast.makeText(this@PinInputScreen, "Transaction Failed", Toast.LENGTH_SHORT).show()
                                val intent = Intent(this@PinInputScreen, PaymentFailureActivity::class.java)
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
                        Log.d(TAG, "Instrument Number in PinInput: ${instrument_number}")

                        //Toast.makeText(this@PinInputScreen, "Transaction Failed: $errorBody", Toast.LENGTH_SHORT).show()
                        val intent = Intent(this@PinInputScreen, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", doubleAmount.toString())
                        intent.putExtra("instrumentNumber", instrument_number)
                        intent.putExtra("transactionId", transactionId)
                        startActivity(intent)
                        finish()

                    }
                }

                override fun onFailure(call: Call<PaymentCreateResponse>, t: Throwable) {
                    Log.e(TAG, "Transaction Failed due to network failure: ${t.message}", t)
                    val intent = Intent(this@PinInputScreen, PaymentFailureActivity::class.java)
                    intent.putExtra("transactionAmount", doubleAmount.toString())
                    intent.putExtra("transactionId", transactionId)
                    intent.putExtra("instrumentNumber", instrument_number)
                    startActivity(intent)
                    finish()
                }
            })
    }
}
