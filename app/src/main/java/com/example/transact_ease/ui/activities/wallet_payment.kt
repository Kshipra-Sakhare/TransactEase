package com.example.transact_ease.ui.activities

import android.os.Bundle
import android.widget.Button
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.utils.LanguageUtils

class wallet_payment : AppCompatActivity() {
    private val TAG = "wallet_payment"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_wallet_payment)

        // Update UI with translations
        updateUITexts()

        // Set up window insets for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val walletGroup = findViewById<RadioGroup>(R.id.walletGroup)
        val walletPayBtn = findViewById<Button>(R.id.walletPayBtn)

        walletPayBtn.setOnClickListener {
            val selectedWalletKey = when (walletGroup.checkedRadioButtonId) {
                R.id.paytmWallet -> "paytm"
                R.id.googlePayWallet -> "google_pay"
                R.id.phonePeWallet -> "phone_pe"
                else -> "none"
            }
            val selectedWallet = LanguageUtils.getString(this, "wallet_payment.$selectedWalletKey")
            val toastMessage = LanguageUtils.getString(this, "wallet_payment.paying_via").format(selectedWallet)
            Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show()
        }
    }

    private fun updateUITexts() {
        // Update UI elements with translated text
        findViewById<TextView>(R.id.titleText).text = LanguageUtils.getString(this, "wallet_payment.title")
        findViewById<RadioButton>(R.id.paytmWallet).text = LanguageUtils.getString(this, "wallet_payment.paytm")
        findViewById<RadioButton>(R.id.googlePayWallet).text = LanguageUtils.getString(this, "wallet_payment.google_pay")
        findViewById<RadioButton>(R.id.phonePeWallet).text = LanguageUtils.getString(this, "wallet_payment.phone_pe")
        findViewById<Button>(R.id.walletPayBtn).text = LanguageUtils.getString(this, "wallet_payment.pay")
    }
}