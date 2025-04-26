package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.ui.activities.payments.Card_Capture
import com.example.transact_ease.ui.activities.payments.CashActivity
import com.example.transact_ease.ui.activities.payments.IzzyPay_QR
import com.example.transact_ease.ui.activities.payments.PaymentActivity
import com.example.transact_ease.ui.activities.payments.PaymentGateway
import com.example.transact_ease.ui.activities.payments.PaymentProcessing
import com.example.transact_ease.ui.activities.payments.QRPaymentActivity
import com.example.transact_ease.utils.LanguageUtils

class Select_Payment_Option : AppCompatActivity() {
    val TAG = "TransactEase"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_select_payment_option)

        // Update UI with translations
        updateUITexts()

        // Set up window insets for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set amount text
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
    }

    private fun updateUITexts() {
        // Update UI elements with translated text
        findViewById<TextView>(R.id.app_title).text = LanguageUtils.getString(this, "payment_option.app_title")
        findViewById<TextView>(R.id.amountLabel).text = LanguageUtils.getString(this, "payment_option.amount_label")
        findViewById<TextView>(R.id.paymentMethodTitle).text = LanguageUtils.getString(this, "payment_option.title")
        findViewById<TextView>(R.id.izzyPaySmartCardText).text = LanguageUtils.getString(this, "payment_option.izzy_smartcard")
        findViewById<TextView>(R.id.izzyPayQRText).text = LanguageUtils.getString(this, "payment_option.izzy_qr")
        findViewById<TextView>(R.id.cashPaymentText).text = LanguageUtils.getString(this, "payment_option.cash")
        findViewById<TextView>(R.id.qrPaymentText).text = LanguageUtils.getString(this, "payment_option.qr")
        findViewById<TextView>(R.id.cardPaymentText).text = LanguageUtils.getString(this, "payment_option.card")
    }

    fun onCashClicked(view: View) {
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this, CashActivity::class.java)
        intent.putExtra("Amount", amount.text.toString())
        intent.putExtra("PAYMENT_MODE", "Cash")
        startActivity(intent)
    }

    fun onIzzyPayQRClicked(view: View) {
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this, PaymentProcessing::class.java)
        intent.putExtra("transactionAmount", amount.text.toString())
        intent.putExtra("PAYMENT_MODE", "IzzyPayQR")
        startActivity(intent)
    }

    fun onQRClicked(view: View) {
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this, QRPaymentActivity::class.java)
        intent.putExtra("Amount", amount.text.toString())
        intent.putExtra("paymentMode", "QR")
        startActivity(intent)
    }

    fun onPayment_GatewayClicked(view: View) {
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this, PaymentGateway::class.java)
        intent.putExtra("Amount", amount.text.toString())
        intent.putExtra("PAYMENT_MODE", "PaymentGateway")
        startActivity(intent)
    }

    fun onIzzyPaySmartCardClicked(view: View) {
        val transactionAmount = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this@Select_Payment_Option, Card_Capture::class.java)
        Log.d(TAG, "Transaction Amount in select payment option $transactionAmount")
        intent.putExtra("transactionAmount", transactionAmount)
        intent.putExtra("PAYMENT_MODE", "IzzyPay SmartCard")
        startActivity(intent)
        finish()
    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@Select_Payment_Option, PaymentActivity::class.java)
        startActivity(intent)
        finish()
    }
}