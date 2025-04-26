package com.example.transact_ease.ui.activities.payments

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.LanguageUtils

class UpiPayment : AppCompatActivity() {

    private lateinit var upiIdInput: EditText
    private lateinit var requestPaymentButton: Button
    private lateinit var cancelButton: Button
    private lateinit var paymentAmount: TextView
    private lateinit var languageManager: LanguageManager
    val TAG = "TransactEase"
    private val UPI_PAYMENT_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_upi_payment)

        // Initialize language manager
        languageManager = LanguageManager(this)

        // Update UI with translated text
        updateUITexts()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize views
        upiIdInput = findViewById(R.id.upiIdInput)
        requestPaymentButton = findViewById(R.id.requestPaymentButton)
        cancelButton = findViewById(R.id.cancelButton)
        paymentAmount = findViewById(R.id.paymentAmount)

        // Get and set payment amount from intent
        val amt = intent.getStringExtra("Amount")
        if (amt.isNullOrEmpty()) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "upi_payment.invalid_amount"),
                Toast.LENGTH_SHORT
            ).show()
            finish()
            return
        }
        paymentAmount.text = "₹$amt"

        // Set up button actions
        requestPaymentButton.setOnClickListener { requestUPIPayment(amt) }
        cancelButton.setOnClickListener { cancelTransaction() }
    }

    private fun requestUPIPayment(amount: String) {
        val upiId = upiIdInput.text.toString().trim()

        // Validate UPI ID
        if (upiId.isEmpty() || !upiId.contains("@")) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "upi_payment.invalid_upi_id"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Create UPI payment intent
        val uri = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", upiId)
            .appendQueryParameter("pn", LanguageUtils.getString(this, "upi_payment.payee_name"))
            .appendQueryParameter("tn", LanguageUtils.getString(this, "upi_payment.transaction_note"))
            .appendQueryParameter("am", amount)
            .appendQueryParameter("cu", "INR")
            .build()

        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = uri
        }

        // Start activity for UPI payment
        try {
            startActivityForResult(intent, UPI_PAYMENT_REQUEST_CODE)
        } catch (e: Exception) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "upi_payment.no_upi_app"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UPI_PAYMENT_REQUEST_CODE) {
            val response = data?.getStringExtra("response")
            if (resultCode == RESULT_OK && response != null) {
                if (response.contains("SUCCESS", ignoreCase = true)) {
                    Toast.makeText(
                        this,
                        LanguageUtils.getString(this, "upi_payment.payment_successful"),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        this,
                        LanguageUtils.getString(this, "upi_payment.payment_failed"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else {
                Toast.makeText(
                    this,
                    LanguageUtils.getString(this, "upi_payment.no_response"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    private fun cancelTransaction() {
        Toast.makeText(
            this,
            LanguageUtils.getString(this, "upi_payment.transaction_cancelled"),
            Toast.LENGTH_SHORT
        ).show()
        finish()
    }

    private fun updateUITexts() {
        findViewById<TextView>(R.id.paying_upi).text =
            LanguageUtils.getString(this, "upi_payment.paying_upi")
        findViewById<EditText>(R.id.upiIdInput).hint =
            LanguageUtils.getString(this, "upi_payment.upi_id_hint")
        findViewById<Button>(R.id.requestPaymentButton).text =
            LanguageUtils.getString(this, "upi_payment.request_payment")
        findViewById<Button>(R.id.cancelButton).text =
            LanguageUtils.getString(this, "upi_payment.cancel_transaction")
    }
}