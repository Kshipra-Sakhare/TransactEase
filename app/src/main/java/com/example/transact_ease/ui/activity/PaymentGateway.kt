package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.databinding.ActivityPaymentGatewayBinding

class PaymentGateway : AppCompatActivity() {

    private lateinit var binding: ActivityPaymentGatewayBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Inflate layout using View Binding
        binding = ActivityPaymentGatewayBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Adjust for system bars
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set click listeners for navigation
        binding.payWithCardButton.setOnClickListener {
            startActivity(Intent(this, credit_debit_card::class.java))
        }

        binding.netBankingButton.setOnClickListener {
            startActivity(Intent(this, net_banking::class.java))
        }

        binding.payWithWalletButton.setOnClickListener {
            startActivity(Intent(this, wallet_payment::class.java))
        }
    }
}
