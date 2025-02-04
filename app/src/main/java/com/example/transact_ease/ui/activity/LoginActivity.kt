package com.example.transact_ease.ui.activity

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.JWT_Token.JwtRequest
import com.example.transact_ease.data.UserLogin.LoginRequest
import com.example.transact_ease.network.RetrofitClient
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Apply system default theme
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)

        enableEdgeToEdge()
        setContentView(R.layout.activity_login2)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }


//        val forgotpassword = findViewById<TextView>(R.id.tvForgotPassword)
//        forgotpassword.setOnClickListener {
//            startActivity(Intent(this@LoginActivity, ForgotPasswordActivity::class.java))
//        }
    }

    private suspend fun authenticateJwt(): String? {
        return try {
            val request = JwtRequest("admin", "aDm1n")
            val response = RetrofitClient.instance.getJwtToken(request)

            if (response.token.isNotEmpty()) {
                withContext(Dispatchers.Main) {
                    //Toast.makeText(this@LoginActivity, "JWT Authenticated!", Toast.LENGTH_SHORT).show()
                }
                response.token
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "JWT Authentication Failed", Toast.LENGTH_SHORT).show()
                }
                null
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Log.d("TransactEase","Error: ${e.message}")
                Toast.makeText(this@LoginActivity, "Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
            null
        }
    }

    private suspend fun loginUser() {
        try {
            val userid = findViewById<TextInputEditText>(R.id.etEmail).text.toString()
            val password = findViewById<TextInputEditText>(R.id.etPassword).text.toString()

            if (userid.isEmpty() || password.isEmpty()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Email and Password are required!", Toast.LENGTH_SHORT).show()
                }
                return
            }

            val request = LoginRequest(userid, password)

            val token = getToken() ?: ""  // Retrieve saved JWT token
            if (token.isEmpty()) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "JWT Token Missing! Please try again.", Toast.LENGTH_SHORT).show()
                }
                return
            }

            val response = RetrofitClient.instance.userLogin("Bearer $token", request)  // Pass token as header

            withContext(Dispatchers.Main) {
                if (response.uid.isNotEmpty()) {
                    Toast.makeText(this@LoginActivity, "Welcome, ${response.fullName}", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                } else {
                    Toast.makeText(this@LoginActivity, "Login Failed. Please Try Again", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Log.d("TransactEase","Login Error: ${e.message}")
                Toast.makeText(this@LoginActivity, "Login Error: ${e.message}", Toast.LENGTH_LONG).show()
            }
        }
    }


    private fun saveToken(token: String) {
        val sharedPref = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        sharedPref.edit().putString("JWT_TOKEN", token).apply()
    }

    private fun getToken(): String? {
        val sharedPref = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("JWT_TOKEN", null)
    }

    fun loginButtonClicked(view: View) {
        CoroutineScope(Dispatchers.IO).launch {
            val token = authenticateJwt()
            if (token != null) {
                saveToken(token)

                // Ensure token is saved before calling loginUser()
                withContext(Dispatchers.IO) {
                    loginUser()
                }
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "JWT Authentication Failed!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}
