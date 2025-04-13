package com.example.transact_ease.ui.activities

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.LanguageUtils

class net_banking : AppCompatActivity() {
    private lateinit var languageManager: LanguageManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_net_banking)

        // Initialize language manager
        languageManager = LanguageManager(this)

        // Update UI with translated text
        updateUITexts()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val bankSpinner = findViewById<Spinner>(R.id.bankSpinner)
        // Create bank list with translatable "Select Bank" option
        val banks = arrayOf(
            LanguageUtils.getString(this, "net_banking.select_bank_option"),
            "SBI", "HDFC", "ICICI", "Axis Bank", "Kotak"
        )
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, banks)
        bankSpinner.adapter = adapter

        val continuePaymentBtn = findViewById<Button>(R.id.continuePaymentBtn)
        continuePaymentBtn.setOnClickListener {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "net_banking.redirecting_to_bank"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private fun updateUITexts() {
        // Update UI elements with translated text
        findViewById<TextView>(R.id.titleText).text = LanguageUtils.getString(this, "net_banking.select_bank")
        findViewById<Button>(R.id.continuePaymentBtn).text = LanguageUtils.getString(this, "net_banking.proceed_to_payment")
    }
}