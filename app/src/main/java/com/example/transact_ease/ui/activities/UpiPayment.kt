package com.example.transact_ease.ui.activities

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

class UpiPayment : AppCompatActivity() {

    private lateinit var upiIdInput: EditText
    private lateinit var requestPaymentButton: Button
    private lateinit var cancelButton: Button
    private lateinit var paymentAmount: TextView

    private val UPI_PAYMENT_REQUEST_CODE = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_upi_payment)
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
            Toast.makeText(this, "Invalid amount received. Please try again.", Toast.LENGTH_SHORT).show()
            finish() // Close activity if no amount is received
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
            Toast.makeText(this, "Please enter a valid UPI ID", Toast.LENGTH_SHORT).show()
            return
        }

        // Create UPI payment intent
        val uri = Uri.parse("upi://pay").buildUpon()
            .appendQueryParameter("pa", upiId) // Payee UPI ID
            .appendQueryParameter("pn", "Your App Name") // Payee Name
            .appendQueryParameter("tn", "Payment for services") // Transaction Note
            .appendQueryParameter("am", amount) // Amount
            .appendQueryParameter("cu", "INR") // Currency
            .build()

        val intent = Intent(Intent.ACTION_VIEW).apply {
            data = uri
        }

        // Start activity for UPI payment
        try {
            startActivityForResult(intent, UPI_PAYMENT_REQUEST_CODE)
        } catch (e: Exception) {
            Toast.makeText(this, "No UPI app found. Please install one to proceed.", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == UPI_PAYMENT_REQUEST_CODE) {
            val response = data?.getStringExtra("response")
            if (resultCode == RESULT_OK && response != null) {
                if (response.contains("SUCCESS", ignoreCase = true)) {
                    Toast.makeText(this, "Payment Successful", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "Payment Failed or Cancelled", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "No response from UPI app. Try again.", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun cancelTransaction() {
        Toast.makeText(this, "Transaction Cancelled", Toast.LENGTH_SHORT).show()
        finish() // Close activity
    }
}
