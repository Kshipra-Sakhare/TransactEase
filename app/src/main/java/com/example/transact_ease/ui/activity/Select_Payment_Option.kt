package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.TextureView
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.PaymentGateway
import com.example.transact_ease.R
import com.example.transact_ease.ui.payments.QRPaymentActivity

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
        startActivity(Intent(this@Select_Payment_Option,CashActivity::class.java))
    }
    fun onUPIClicked(view: View) {
        startActivity(Intent(this@Select_Payment_Option,UpiPayment::class.java))
    }
    fun onQRClicked(view: View) {
        startActivity(Intent(this@Select_Payment_Option, QRPaymentActivity::class.java))
    }
    fun onPayment_GatewayClicked(view: View) {
        startActivity(Intent(this@Select_Payment_Option, PaymentGateway::class.java))
    }
//    fun onNFCClicked(view: View) {
//        startActivity(Intent(this@PaymentActivity,DashboardActivity::class.java))
//    }

}