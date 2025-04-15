package com.example.transact_ease.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.ResetPassword.ResetPasswordRequest
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.data.model.UserLogin.UserResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import com.example.transact_ease.network.api.RetrofitClient
import com.google.android.material.textfield.TextInputLayout
import kotlinx.coroutines.withContext

class ResetNewPassword : AppCompatActivity() {
    val TAG = "TransactEase"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_new_password)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun onContinueButtonClicked(view: View) {
        val oldPassword = findViewById<TextInputLayout>(R.id.etOldPassword).editText?.text.toString()
        val newPassword = findViewById<TextInputLayout>(R.id.etNewPassword).editText?.text.toString()
        val confirmPassword = findViewById<TextInputLayout>(R.id.etConfirmPassword).editText?.text.toString()


        Log.d(TAG, newPassword)
        Log.d(TAG, confirmPassword)

        // Validate input fields
        if (!validateInputs(oldPassword, newPassword, confirmPassword)) {
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Get the saved token
                val token = getToken()
                if (token.isNullOrEmpty()) {
                    withContext(Dispatchers.Main){
                        Toast.makeText(this@ResetNewPassword, "Authentication token not found", Toast.LENGTH_SHORT).show()
                    }
                    return@launch
                }

                // Create the reset password request
                val resetPasswordRequest = ResetPasswordRequest(
                    username = getUsernameFromPreferences(),
                    oldPassword = oldPassword,
                    newPassword = newPassword,
                    confirmNewPassword = confirmPassword
                )

                // Make the API call
                val response = RetrofitClient.instance.ResetPassword("Bearer $token", resetPasswordRequest)

                withContext(Dispatchers.Main){
                    // Handle successful response
                    Toast.makeText(this@ResetNewPassword, response.message, Toast.LENGTH_SHORT).show()
                }

                val intent = Intent(this@ResetNewPassword, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                //finish()
            } catch (e: Exception) {
                // Handle network or other errors
                val errorMessage = when (e) {
                    is HttpException -> {
                        // Handle HTTP errors (like 400, 401, 500, etc.)
                        when (e.code()) {
                            400 -> "Invalid request"
                            401 -> "Unauthorized. Please log in again."
                            500 -> "Server error. Please try again later."
                            else -> "An error occurred: ${e.message()}"
                        }
                    }
                    is IOException -> "Network error. Please check your connection."
                    else -> "An unexpected error occurred: ${e.message}"
                }

                Log.d(TAG,errorMessage)
                val intent = Intent(this@ResetNewPassword, DashboardActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
            }
        }
    }

    private fun validateInputs(oldPassword: String, newPassword: String, confirmPassword: String): Boolean {
        return when {
            oldPassword.isEmpty() -> {
                Toast.makeText(this, "Old password cannot be empty", Toast.LENGTH_SHORT).show()
                false
            }
            newPassword.isEmpty() -> {
                Toast.makeText(this, "New password cannot be empty", Toast.LENGTH_SHORT).show()
                false
            }
            confirmPassword.isEmpty() -> {
                Toast.makeText(this, "Confirm password cannot be empty", Toast.LENGTH_SHORT).show()
                false
            }
            newPassword != confirmPassword -> {
                Toast.makeText(this, "New passwords do not match", Toast.LENGTH_SHORT).show()
                false
            }
            newPassword.length < 8 -> {
                Toast.makeText(this, "Password must be at least 8 characters long", Toast.LENGTH_SHORT).show()
                false
            }
            else -> true
        }
    }

    private fun getUsernameFromPreferences(): String {
        val userProfile = ResponseData.getFromPreferences(this)
        return userProfile!!.username
    }

    private fun getToken(): String? {
        val sharedPref = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("JWT_TOKEN", null)
    }
}