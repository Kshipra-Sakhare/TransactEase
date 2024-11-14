package com.example.transact_ease.ui.activity

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.ui.payments.QRPaymentActivity

class PaymentActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val amount=findViewById<EditText>(R.id.amountText)
        amount.setRawInputType(Configuration.KEYBOARD_12KEY or InputType.TYPE_NUMBER_FLAG_DECIMAL)
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this@PaymentActivity,DashboardActivity::class.java))
    }

    fun onProceedButtonClicked(view: View) {
        Log.d("PaymentActivity", "Proceed button clicked, starting Select_Payment_Option")
        startActivity(Intent(this@PaymentActivity,Select_Payment_Option::class.java))
    }





}