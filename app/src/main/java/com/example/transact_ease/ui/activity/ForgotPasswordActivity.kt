package com.example.transact_ease.ui.activity

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.transact_ease.R
import com.example.transact_ease.network.EmailService
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ForgotPasswordActivity : AppCompatActivity() {
    private val TAG = "ForgotPasswordActivity"

    private lateinit var emailInput: TextInputEditText
    private lateinit var otpInput: TextInputEditText
    private lateinit var newPasswordInput: TextInputEditText
    private lateinit var tilOTP: TextInputLayout
    private lateinit var tilNewPassword: TextInputLayout
    private lateinit var actionButton: MaterialButton
    private lateinit var progressBar: ProgressBar

    private val emailService = EmailService()
    private var currentState = PasswordResetState.EMAIL_INPUT
    private var generatedOTP: String = ""
    private var userEmail: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_forgot_password)

        setupViews()
        setupListeners()
    }

    private fun setupViews() {
        emailInput = findViewById(R.id.etEmail)
        otpInput = findViewById(R.id.etOTP)
        newPasswordInput = findViewById(R.id.etNewPassword)
        tilOTP = findViewById(R.id.tilOTP)
        tilNewPassword = findViewById(R.id.tilNewPassword)
        actionButton = findViewById(R.id.btnAction)
        progressBar = findViewById(R.id.progressBar)
    }

    private fun setupListeners() {
        actionButton.setOnClickListener {
            when (currentState) {
                PasswordResetState.EMAIL_INPUT -> handleEmailSubmission()
                PasswordResetState.OTP_INPUT -> handleOTPVerification()
                PasswordResetState.PASSWORD_RESET -> handlePasswordReset()
            }
        }
    }

    private fun handleEmailSubmission() {
        val email = emailInput.text?.toString()?.trim() ?: ""
        if (isValidEmail(email)) {
            userEmail = email
            sendOTP(email)
        } else {
            showError("Please enter a valid email address")
        }
    }

    private fun sendOTP(email: String) {
        showLoading(true)
        generatedOTP = generateOTP()

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val result = emailService.sendOTP(email, generatedOTP)

                withContext(Dispatchers.Main) {
                    showLoading(false)
                    result.fold(
                        onSuccess = {
                            updateState(PasswordResetState.OTP_INPUT)
                            showSuccess("OTP sent to your email")
                        },
                        onFailure = { exception ->
                            Log.e(TAG, "Error sending OTP", exception)
                            showError("Failed to send OTP: ${exception.message}")
                        }
                    )
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in sendOTP", e)
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showError("An error occurred. Please try again later.")
                }
            }
        }
    }

    private fun handleOTPVerification() {
        val enteredOTP = otpInput.text?.toString()?.trim() ?: ""
        if (enteredOTP == generatedOTP) {
            updateState(PasswordResetState.PASSWORD_RESET)
        } else {
            showError("Invalid OTP. Please try again.")
        }
    }

    private fun handlePasswordReset() {
        val newPassword = newPasswordInput.text?.toString()?.trim() ?: ""
        if (isValidPassword(newPassword)) {
            resetPassword(newPassword)
        } else {
            showError("Password must be at least 8 characters long")
        }
    }

    private fun resetPassword(newPassword: String) {
        showLoading(true)
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                // Implement your password reset logic here
                val success = true // Replace with actual API call

                withContext(Dispatchers.Main) {
                    showLoading(false)
                    if (success) {
                        showSuccess("Password reset successfully")
                        finish()
                    } else {
                        showError("Failed to reset password. Please try again.")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showError("An error occurred while resetting password")
                }
            }
        }
    }

    private fun generateOTP(): String = "%06d".format((Math.random() * 1000000).toInt())

    private fun isValidEmail(email: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

    private fun isValidPassword(password: String): Boolean =
        password.length >= 8

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        actionButton.isEnabled = !show
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    private fun showSuccess(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun updateState(newState: PasswordResetState) {
        currentState = newState
        when (newState) {
            PasswordResetState.EMAIL_INPUT -> {
                tilOTP.visibility = View.GONE
                tilNewPassword.visibility = View.GONE
                actionButton.text = "Send OTP"
            }
            PasswordResetState.OTP_INPUT -> {
                tilOTP.visibility = View.VISIBLE
                tilNewPassword.visibility = View.GONE
                actionButton.text = "Verify OTP"
            }
            PasswordResetState.PASSWORD_RESET -> {
                tilNewPassword.visibility = View.VISIBLE
                actionButton.text = "Reset Password"
            }
        }
    }
}

enum class PasswordResetState {
    EMAIL_INPUT,
    OTP_INPUT,
    PASSWORD_RESET
}