package com.example.transact_ease.ui.activities

import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class wallet_payment : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_wallet_payment)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val walletGroup = findViewById<RadioGroup>(R.id.walletGroup)
        val walletPayBtn = findViewById<Button>(R.id.walletPayBtn)

        walletPayBtn.setOnClickListener {
            val selectedWallet = when (walletGroup.checkedRadioButtonId) {
                R.id.paytmWallet -> "Paytm"
                R.id.googlePayWallet -> "Google Pay"
                R.id.phonePeWallet -> "PhonePe"
                else -> "None"
            }
            Toast.makeText(this, "Paying via $selectedWallet", Toast.LENGTH_SHORT).show()
        }
    }
}