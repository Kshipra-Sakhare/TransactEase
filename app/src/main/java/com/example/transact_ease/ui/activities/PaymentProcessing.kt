package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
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
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.TransactionUtils
import com.example.transact_ease.utils.LanguageUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

class PaymentProcessing : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment_processing)

        Log.d("TRANSACTEASE", "Payment Processing Started")

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        applyTranslations()

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)
        val amountText = findViewById<TextView>(R.id.amountText)

        val amountPayable = intent.getStringExtra("transactionAmount")?.toDoubleOrNull() ?: 0.0
        Log.d("TRANSACTEASE", "in paymentprocessing Received Amount: $amountPayable")
        amountText.text = "₹ %.2f".format(amountPayable)

        val transactionId = intent.getStringExtra("transactionId") ?: "N/A"
        Log.d("TRANSACTEASE", "in paymentprocessing Received Transaction ID: $transactionId")

        val requestId = intent.getStringExtra("requestId") ?: "N/A"
        Log.d("TRANSACTEASE", "in paymentprocessing Received Request ID: $requestId")

        val orderId = intent.getStringExtra("orderId") ?: "N/A"
        Log.d("TRANSACTEASE", "in paymentprocessing Received Transaction ID: $orderId")

        val invoiceId = intent.getStringExtra("invoiceId") ?: "N/A"
        Log.d("TRANSACTEASE", "in paymentprocessing Received Request ID: $invoiceId")

        val paymentMode = intent.getStringExtra("PAYMENT_MODE") ?: "N/A"
        Log.d("TRANSACTEASE", "in paymentprocessing Received PAYMENT_MODE: $paymentMode")

        progressBar.visibility = View.VISIBLE

        when(paymentMode){
            "Cash"-> Handler(Looper.getMainLooper()).postDelayed({
                generateConfirmRequest(transactionId, amountPayable, requestId, orderId, invoiceId, null, null)
                progressBar.visibility = View.GONE
            }, 3000)

            "IzzyPay SmartCard"-> Handler(Looper.getMainLooper()).postDelayed({
                val instrumentNumber = intent.getStringExtra("instrumentNumber")
                generateConfirmRequest(transactionId, amountPayable, requestId, orderId, invoiceId, instrumentNumber.toString(), "IzzyPay SmartCard")
                Log.d("TRANSACTEASE", "Instrument number in PaymentProcessing $instrumentNumber")
                progressBar.visibility = View.GONE
            }, 3000)
        }
    }

    private fun applyTranslations() {
        findViewById<TextView>(R.id.appTitle).text = LanguageUtils.getString(this, "payment_processing.banner")
        findViewById<TextView>(R.id.tvTotalAmount).text = LanguageUtils.getString(this, "payment_processing.total_amount")
    }

    private fun generateConfirmRequest(transactionId: String, amountPayable:Double, requestId:String, orderId: String, invoiceId: String, instrumentNumber:String?, instrumentType:String?) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token == null) {
            Log.e("TRANSACTEASE", "JWT Token not found in SharedPreferences")
            Toast.makeText(this, LanguageUtils.getString(this, "payment_processing.user_not_authenticated"), Toast.LENGTH_SHORT).show()
            return
        } else {
            Log.d("TRANSACTEASE", "JWT Token: $token")
        }

        Log.d("TRANSACTEASE", intent.getStringExtra("responseToken") ?: "")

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
                token = intent.getStringExtra("responseToken") ?: "",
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

        Log.d("TRANSACTEASE","Payment Confirm Request: $request")

        RetrofitClient.instance.generatePaymentConfirmRequest("Bearer $token", request)
            .enqueue(object : Callback<PaymentConfirmResponse> {
                override fun onResponse(call: Call<PaymentConfirmResponse>, response: Response<PaymentConfirmResponse>) {
                    if (response.isSuccessful) {
                        Log.d("TRANSACTEASE",response.toString())
                        response.body()?.let {
                            if (it.responseCode == "0") {
                                //Toast.makeText(this@PaymentProcessing, LanguageUtils.getString(this@PaymentProcessing, "payment_processing.payment_confirmed"), Toast.LENGTH_SHORT).show()
                                Log.d("TRANSACTEASE","Payment Confirm Response: $response")
                                Log.d("Payment Confirm", "Payment is confirmed.")

                                val intent = Intent(this@PaymentProcessing, PaymentSuccessActivity::class.java)
                                intent.putExtra("transactionAmount", amountPayable.toString())
                                intent.putExtra("transactionId", transactionId)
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
                        Log.d("TRANSACTEASE", "In Payment Response failed: Code ${response.code()}, Message: ${response.message()}, Error Body: $errorBody")
                        val intent = Intent(this@PaymentProcessing, PaymentFailureActivity::class.java)
                        intent.putExtra("transactionAmount", amountPayable.toString())
                        intent.putExtra("transactionId", transactionId)
                        intent.putExtra("instrumentNumber", instrumentNumber)
                        startActivity(intent)
                        finish()
                    }
                }

                override fun onFailure(call: Call<PaymentConfirmResponse>, t: Throwable) {
                    Toast.makeText(this@PaymentProcessing, LanguageUtils.getString(this@PaymentProcessing, "payment_processing.payment_failed"), Toast.LENGTH_SHORT).show()
                    Log.d("TRANSACTEASE", "In Payment Processing "+t.message)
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