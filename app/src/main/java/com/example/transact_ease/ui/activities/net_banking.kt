package com.example.transact_ease.ui.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class net_banking : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_net_banking)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bankSpinner = findViewById<Spinner>(R.id.bankSpinner)
        val banks = arrayOf("Select Bank", "SBI", "HDFC", "ICICI", "Axis Bank", "Kotak")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, banks)
        bankSpinner.adapter = adapter

        val continuePaymentBtn = findViewById<Button>(R.id.continuePaymentBtn)
        continuePaymentBtn.setOnClickListener {
            Toast.makeText(this, "Redirecting to Bank", Toast.LENGTH_SHORT).show()
        }
    }
}