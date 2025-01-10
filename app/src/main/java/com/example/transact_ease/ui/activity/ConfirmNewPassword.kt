package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.addCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.databinding.ActivityConfirmNewPasswordBinding

class ConfirmNewPassword : AppCompatActivity() {
    private lateinit var binding: ActivityConfirmNewPasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityConfirmNewPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Handle back press using OnBackPressedCallback
        onBackPressedDispatcher.addCallback(this) {
            navigateBackAndClear()
        }

        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Handle Submit button click
        binding.btnSubmit.setOnClickListener {
            val intent = Intent(this, ResetPassword::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }

        // Handle Cancel button click
        binding.btnCancel.setOnClickListener {
            navigateBackAndClear()
        }
    }

    private fun navigateBackAndClear() {
        val intent = Intent(this, ResetPassword::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
        startActivity(intent)
        finish()
    }
}