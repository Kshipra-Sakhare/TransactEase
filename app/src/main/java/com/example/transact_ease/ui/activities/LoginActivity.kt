package com.example.transact_ease.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.JWT_Token.JwtRequest
import com.example.transact_ease.data.model.UserLogin.LoginRequest
import com.example.transact_ease.data.model.UserLogin.UserResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import androidx.core.content.edit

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
    }

    private suspend fun authenticateJwt(): String? {
        return try {
            val request = JwtRequest("admin", "aDm1n")
            val response = RetrofitClient.instance.getJwtToken(request)

            if (response.token.isNotEmpty()) {
                saveToken(response.token)
                Log.d("TransactEase", "JWT Authentication successful: ${response.token}")
                response.token
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "Invalid credentials. Please try again.", Toast.LENGTH_SHORT).show()
                }
                null
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Log.d("TransactEase", "JWT Error: ${e.message}")
                Toast.makeText(this@LoginActivity, "JWT Authentication Failed.", Toast.LENGTH_LONG).show()
            }
            null
        }
    }

    private suspend fun loginUser(userid: String, password: String, token: String) {
        try {
            val request = LoginRequest(userid, password)
            val response = RetrofitClient.instance.userLogin("Bearer $token", request)

            withContext(Dispatchers.Main) {
                if (response != null) {
                    // Save user profile data from UserResponse
                    val userProfile = UserResponse(
                        uid = response.uid,
                        username = response.username,
                        fullname = response.fullname,
                        phonenumber = response.phonenumber,
                        role = response.role,
                        email = response.email,
                        state = response.state,
                        city = response.city,
                        sol_id = response.sol_id,
                        employeeid = response.employeeid,
                        lastlogin = response.lastlogin,
                        pincode = response.pincode
                    )
                    UserResponse.saveToPreferences(this@LoginActivity, userProfile)

                    val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
                    sharedPref.edit() { putString("user_email", response.email) }
                    Toast.makeText(this@LoginActivity, "Welcome, ${response.fullname}", Toast.LENGTH_LONG).show()
                    startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                } else {
                    Toast.makeText(this@LoginActivity, "Invalid credentials. Please try again.", Toast.LENGTH_SHORT).show()
                }
            }
        }  catch (e: HttpException) {
            withContext(Dispatchers.Main) {
                Log.d("TransactEase", "Login Error: HTTP ${e.code()} - ${e.message()}")
                Toast.makeText(this@LoginActivity, "Login Failed. Please Try Again.", Toast.LENGTH_LONG).show()
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Log.d("TransactEase", "Login Error: ${e.message}")
                Toast.makeText(this@LoginActivity, "Login Error. Please Try Again.", Toast.LENGTH_LONG).show()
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
        val emailInput = findViewById<TextInputEditText>(R.id.etEmail)
        val passwordInput = findViewById<TextInputEditText>(R.id.etPassword)

        val userid = emailInput.text.toString()
        val password = passwordInput.text.toString()

        if (userid.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Email and Password are required!", Toast.LENGTH_SHORT).show()
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            val token = authenticateJwt()
            if (token != null) {
                loginUser(userid, password, token)
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(this@LoginActivity, "JWT Authentication Failed!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
}