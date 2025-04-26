package com.example.transact_ease.ui.activities.resetpassword

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.ResetPassword.ResetPasswordRequest
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.utils.LanguageUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.ui.activities.DashboardActivity
import com.example.transact_ease.ui.activities.LoginActivity
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.withContext

class ResetNewPassword : AppCompatActivity() {
    private val TAG = "ResetNewPassword"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_new_password)

        // Apply translations to UI elements
        updateUITexts()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun updateUITexts() {
        // Update banner and title
        findViewById<TextView>(R.id.tvBanner)?.text = LanguageUtils.getString(this, "reset_new_password.banner")
        findViewById<TextView>(R.id.tvResetPassword)?.text = LanguageUtils.getString(this, "reset_new_password.title")

        // Update input field hints
        findViewById<TextInputLayout>(R.id.etOldPassword)?.hint = LanguageUtils.getString(this, "reset_new_password.old_password_hint")
        findViewById<TextInputLayout>(R.id.etNewPassword)?.hint = LanguageUtils.getString(this, "reset_new_password.new_password_hint")
        findViewById<TextInputLayout>(R.id.etConfirmPassword)?.hint = LanguageUtils.getString(this, "reset_new_password.confirm_password_hint")

        // Update button texts
        findViewById<Button>(R.id.btnSubmit)?.text = LanguageUtils.getString(this, "reset_new_password.submit_button")
        findViewById<Button>(R.id.btnCancel)?.text = LanguageUtils.getString(this, "reset_new_password.cancel_button")
    }

    fun onContinueButtonClicked(view: View) {
        val oldPassword = findViewById<TextInputLayout>(R.id.etOldPassword).editText?.text.toString()
        val newPassword = findViewById<TextInputLayout>(R.id.etNewPassword).editText?.text.toString()
        val confirmPassword = findViewById<TextInputLayout>(R.id.etConfirmPassword).editText?.text.toString()

        Log.d(TAG, "New password: $newPassword, Confirm password: $confirmPassword")

        if (!validateInputs(oldPassword, newPassword, confirmPassword)) {
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val token = getToken()
                if (token.isNullOrEmpty()) {
                    withContext(Dispatchers.Main) {
                        showToast("reset_new_password.error_token_not_found")
                    }
                    return@launch
                }

                val resetPasswordRequest = ResetPasswordRequest(
                    username = getUsernameFromPreferences(),
                    oldPassword = oldPassword,
                    newPassword = newPassword,
                    confirmNewPassword = confirmPassword
                )

                val response = RetrofitClient.instance.ResetPassword("Bearer $token", resetPasswordRequest)

                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@ResetNewPassword,
                        response.message,
                        Toast.LENGTH_SHORT
                    ).show()
                }

                navigateToLogin()
            } catch (e: Exception) {
                handleError(e)
            }
        }
    }

    private fun validateInputs(
        oldPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Boolean {
        return when {
            oldPassword.isEmpty() -> {
                showToast("reset_new_password.error_old_password_empty")
                false
            }
            newPassword.isEmpty() -> {
                showToast("reset_new_password.error_new_password_empty")
                false
            }
            confirmPassword.isEmpty() -> {
                showToast("reset_new_password.error_confirm_password_empty")
                false
            }
            newPassword != confirmPassword -> {
                showToast("reset_new_password.error_passwords_not_match")
                false
            }
            newPassword.length < 8 -> {
                showToast("reset_new_password.error_password_too_short")
                false
            }
            else -> true
        }
    }

    private fun handleError(e: Exception) {
        val errorMessage = when (e) {
            is HttpException -> {
                when (e.code()) {
                    400 -> LanguageUtils.getString(this, "reset_new_password.error_invalid_request")
                    401 -> LanguageUtils.getString(this, "reset_new_password.error_unauthorized")
                    500 -> LanguageUtils.getString(this, "reset_new_password.error_server")
                    else -> "${LanguageUtils.getString(this, "reset_new_password.error_generic")}: ${e.message()}"
                }
            }
            is IOException -> LanguageUtils.getString(this, "reset_new_password.error_network")
            else -> "${LanguageUtils.getString(this, "reset_new_password.error_unexpected")}: ${e.message}"
        }

        Log.e(TAG, errorMessage)
        showToast(errorMessage)
        navigateToDashboard()
    }

    private fun showToast(messageKey: String) {
        val message = if (messageKey.startsWith("reset_new_password.")) {
            LanguageUtils.getString(this, messageKey)
        } else {
            messageKey
        }
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    private fun navigateToDashboard() {
        val intent = Intent(this, DashboardActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
    }

    private fun getUsernameFromPreferences(): String {
        val userProfile = ResponseData.getFromPreferences(this)
        return userProfile?.username ?: ""
    }

    private fun getToken(): String? {
        val sharedPref = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("JWT_TOKEN", null)
    }

    fun onCancelButtonClicked(view: View) {
        finish()
    }
}