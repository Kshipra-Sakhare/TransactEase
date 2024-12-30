package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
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

        // Set initial button state
        actionButton.isEnabled = true

        actionButton.apply {
            isEnabled = true
            setTextColor(ContextCompat.getColor(context, android.R.color.white))
            alpha = 1.0f // Ensure text is fully opaque
        }
    }

    private fun setupListeners() {
        actionButton.setOnClickListener {
            when (currentState) {
                PasswordResetState.EMAIL_INPUT -> handleEmailSubmission()
                PasswordResetState.OTP_INPUT -> handleOTPVerification()
                PasswordResetState.PASSWORD_RESET -> handlePasswordReset()
            }
        }

        // Enable/disable reset button based on password input
        newPasswordInput.addTextChangedListener(object : android.text.TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: android.text.Editable?) {
                if (currentState == PasswordResetState.PASSWORD_RESET) {
                    actionButton.isEnabled = isValidPassword(s?.toString() ?: "")
                }
            }
        })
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

        lifecycleScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    emailService.sendOTP(email, generatedOTP)
                }

                withContext(Dispatchers.Main) {
                    showLoading(false)
                    result.fold(
                        onSuccess = {
                            showSuccess("OTP sent successfully!")
                            updateState(PasswordResetState.OTP_INPUT)
                        },
                        onFailure = { exception ->
                            val errorMessage = when {
                                exception.message?.contains("authentication failed", ignoreCase = true) == true ->
                                    "Email authentication failed. Please check email service credentials."
                                exception.message?.contains("network", ignoreCase = true) == true ->
                                    "Network error. Please check your internet connection."
                                else -> "Error: ${exception.message}"
                            }
                            showError(errorMessage)
                            Log.e(TAG, "Email sending failed", exception)
                        }
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    val errorMessage = "Unexpected error: ${e.message}"
                    showError(errorMessage)
                    Log.e(TAG, "Exception in sendOTP", e)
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
        lifecycleScope.launch {
            try {
                // Implement your password reset logic here
                val success = true // Replace with actual API call

                withContext(Dispatchers.Main) {
                    showLoading(false)
                    if (success) {
                        showSuccess("Password reset successfully")
                        // Navigate to LoginActivity
                        navigateToLogin()
                    } else {
                        showError("Failed to reset password. Please try again.")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showLoading(false)
                    showError("An error occurred while resetting password: ${e.message}")
                    Log.e(TAG, "Password reset failed", e)
                }
            }
        }
    }

    private fun navigateToLogin() {
        // Create intent for LoginActivity
        val intent = Intent(this, LoginActivity::class.java).apply {
            // Clear the back stack so user can't go back to password reset flow
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }

    private fun generateOTP(): String = "%05d".format((Math.random() * 100000).toInt())

    private fun isValidEmail(email: String): Boolean =
        android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()

    private fun isValidPassword(password: String): Boolean =
        password.length >= 8

    private fun showLoading(show: Boolean) {
        progressBar.visibility = if (show) View.VISIBLE else View.GONE
        actionButton.isEnabled = !show
        // Maintain text visibility even when disabled
        var alpha = if (show) 0.6f else 1.0f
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
                actionButton.text = getString(R.string.send_otp)
                actionButton.isEnabled = true
            }
            PasswordResetState.OTP_INPUT -> {
                tilOTP.visibility = View.VISIBLE
                tilNewPassword.visibility = View.GONE
                actionButton.text = getString(R.string.verify_otp)
                actionButton.isEnabled = true
            }
            PasswordResetState.PASSWORD_RESET -> {
                tilNewPassword.visibility = View.VISIBLE
                actionButton.text = getString(R.string.reset_password)
                // Initially disable the reset button until a valid password is entered
                actionButton.isEnabled = isValidPassword(newPasswordInput.text?.toString() ?: "")
            }
        }
    }

    private fun updateButton(text: String, enabled: Boolean) {
        actionButton.apply {
            this.text = text
            this.isEnabled = enabled
            // Keep text visible but show disabled state
            alpha = if (enabled) 1.0f else 0.6f
            // Ensure text color stays visible
            setTextColor(ContextCompat.getColor(context, android.R.color.white))
        }
    }


}

enum class PasswordResetState {
    EMAIL_INPUT,
    OTP_INPUT,
    PASSWORD_RESET
}