package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class PaymentProcessing : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment_processing)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val progressBar = findViewById<ProgressBar>(R.id.progressBar)

        val amounttext = findViewById<TextView>(R.id.amountText)

        val amountPayable = intent.getStringExtra("Amount")?.toDoubleOrNull() ?: 0.0
        amounttext.text = "₹ %.2f".format(amountPayable)


        // Show the progress bar
        progressBar.visibility = View.VISIBLE

        // Simulate a delay and hide the progress bar
        Handler(Looper.getMainLooper()).postDelayed({
            progressBar.visibility = View.GONE
            val amount = amounttext.text.toString()
            Log.d("AMOUNT", amount)
            val intent = Intent(this, PaymentSuccessActivity::class.java)
            intent.putExtra("Amount", amount) // Pass the correct amount value
            startActivity(intent)
            finish()
        }, 3000)


//        Handler(Looper.getMainLooper()).postDelayed({
//            val intent = Intent(this, PaymentSuccessActivity::class.java)
//            startActivity(intent)
//            finish() // Close the current activity
//        }, 2000)
    }
}