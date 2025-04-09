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

class Select_Payment_Option : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_select_payment_option)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"

    }
    fun onCashClicked(view: View) {
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this,CashActivity::class.java)
        intent.putExtra("Amount",amount.text.toString())
        startActivity(intent)
    }
    fun onUPIClicked(view: View) {
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this,UpiPayment::class.java)
        intent.putExtra("Amount",amount.text.toString())
        startActivity(intent)
    }
    fun onQRClicked(view: View) {
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this, QRPaymentActivity::class.java)
        intent.putExtra("Amount",amount.text.toString())
        startActivity(intent)
    }
    fun onPayment_GatewayClicked(view: View) {
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("Amount") ?: "N/A"
        val intent = Intent(this, PaymentGateway::class.java)
        intent.putExtra("Amount",amount.text.toString())
        startActivity(intent)
    }
    fun onIzzyPaySmartCardClicked(view: View) {
        val transactionAmount = intent.getStringExtra("Amount") ?: "N/A" // Get the amount from the received intent
        val intent = Intent(this@Select_Payment_Option, Card_Capture::class.java)
        Log.d("Transactease", "Transaction Amount in select payment option $transactionAmount")
        intent.putExtra("transactionAmount", transactionAmount) // Pass the amount correctly
        startActivity(intent)
        finish()
    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@Select_Payment_Option, PaymentActivity::class.java)
        startActivity(intent)
        finish()
    }

//    fun onNFCClicked(view: View) {
//        startActivity(Intent(this@PaymentActivity,DashboardActivity::class.java))
//    }

}