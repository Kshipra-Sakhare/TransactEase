package com.example.transact_ease.ui.activity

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
    }
}
