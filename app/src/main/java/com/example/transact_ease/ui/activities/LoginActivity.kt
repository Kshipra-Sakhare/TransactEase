package com.example.transact_ease.ui.activities

import android.content.Context
import android.content.Intent
import android.graphics.RenderEffect
import android.graphics.Shader
import android.os.Build
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.JWT_Token.JwtRequest
import com.example.transact_ease.data.model.UserLogin.LoginRequest
import com.example.transact_ease.data.model.UserLogin.UserResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.LanguageUtils
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import androidx.core.content.edit
import com.example.transact_ease.data.model.UserLogin.ResponseData
import kotlinx.coroutines.delay

class LoginActivity : AppCompatActivity() {

    private lateinit var loginButton: Button
    private lateinit var loadingLayout: FrameLayout
    val TAG = "TransactEase"


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

       enableEdgeToEdge()
        setContentView(R.layout.activity_login2)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        loginButton=findViewById(R.id.btnLogin)
        loginButton.isClickable=true
        loadingLayout = findViewById<FrameLayout>(R.id.loadingOverlay)

        // Update UI texts with translations
        updateUITexts()
    }

    private fun updateUITexts() {
        // Update all UI elements with translated text
        findViewById<TextView>(R.id.tvWelcome).text = LanguageUtils.getString(this, "login.welcome")
        findViewById<TextView>(R.id.tvlogintoaccount).text = LanguageUtils.getString(this, "login.login_to_account")
        findViewById<TextView>(R.id.email).text = LanguageUtils.getString(this, "login.user_id")
        findViewById<TextView>(R.id.password).text = LanguageUtils.getString(this, "login.password")
        findViewById<Button>(R.id.btnLogin).text = LanguageUtils.getString(this, "login.login_button")

        // Update text input hints
        findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.tilEmail).hint =
            LanguageUtils.getString(this, "login.user_id_hint")
        findViewById<com.google.android.material.textfield.TextInputLayout>(R.id.tilPassword).hint =
            LanguageUtils.getString(this, "login.password_hint")
    }

    private suspend fun authenticateJwt(): String? {
        return try {
            val request = JwtRequest("admin", "aDm1n")
            val response = RetrofitClient.instance.getJwtToken(request)

            if (response.token.isNotEmpty()) {
                saveToken(response.token)
                Log.d(TAG, "JWT Authentication successful: ${response.token}")
                response.token
            } else {
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@LoginActivity,
                        LanguageUtils.getString(this@LoginActivity, "login.invalid_credentials"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                null
            }
        } catch (e: Exception) {
            withContext(Dispatchers.Main) {
                Log.d(TAG, "JWT Error: ${e.message}")
                Toast.makeText(
                    this@LoginActivity,
                    LanguageUtils.getString(this@LoginActivity, "login.jwt_failed"),
                    Toast.LENGTH_LONG
                ).show()
            }
            null
        }
    }

    private suspend fun loginUser(userid: String, password: String, token: String) {
        try {
            val request = LoginRequest(userid, password)
            val response = RetrofitClient.instance.userLogin("Bearer $token", request)

            withContext(Dispatchers.Main) {
                if (response.responseCode=="200") {
                    // Save user profile data from UserResponse
                    val userProfile = ResponseData(
                        uid = response.responseData.uid,
                        username = response.responseData.username,
                        fullname = response.responseData.fullname,
                        phonenumber = response.responseData.phonenumber,
                        role = response.responseData.role,
                        email = response.responseData.email,
                        state = response.responseData.state,
                        city = response.responseData.city,
                        sol_id = response.responseData.sol_id,
                        employeeid = response.responseData.employeeid,
                        lastlogin = response.responseData.lastlogin,
                        pincode = response.responseData.pincode
                    )
                    ResponseData.saveToPreferences(this@LoginActivity, userProfile)

                    val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
                    sharedPref.edit() { putString("user_email", response.responseData.email) }
                    val bgImage = findViewById<CardView>(R.id.ivLogo)
                    loadingLayout.visibility = View.GONE
                    bgImage.alpha = 0.1f
                    Toast.makeText(
                        this@LoginActivity,
                        LanguageUtils.getString(this@LoginActivity, "login.welcome_message", response.responseData.fullname),
                        Toast.LENGTH_LONG
                    ).show()
                    startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                }
                else {
                    Toast.makeText(
                        this@LoginActivity,
                        LanguageUtils.getString(this@LoginActivity, "login.invalid_credentials"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                loginButton.isClickable=true
                loadingLayout.visibility = View.GONE
            }
        } catch (e: HttpException) {
            withContext(Dispatchers.Main) {
                loginButton.isClickable=true
                Log.d(TAG, "Login Error: HTTP ${e.code()} - ${e.message()}")
                Toast.makeText(
                    this@LoginActivity,
                    LanguageUtils.getString(this@LoginActivity, "login.login_failed"),
                    Toast.LENGTH_LONG
                ).show()
                loadingLayout.visibility = View.GONE
            }
        } catch (e: Exception) {
            loginButton.isClickable=true
            withContext(Dispatchers.Main) {
                Log.d(TAG, "Login Error: ${e.message}")
                Toast.makeText(
                    this@LoginActivity,
                    LanguageUtils.getString(this@LoginActivity, "login.login_error"),
                    Toast.LENGTH_LONG
                ).show()
                loadingLayout.visibility = View.GONE
            }
        }
    }

    fun loginButtonClicked(view: View) {
        val emailInput = findViewById<TextInputEditText>(R.id.etEmail)
        val passwordInput = findViewById<TextInputEditText>(R.id.etPassword)

        val userid = emailInput.text.toString()
        val password = passwordInput.text.toString()

        if (userid.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "login.required_fields"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        loginButton.isClickable = false
        loadingLayout.visibility = View.VISIBLE

        CoroutineScope(Dispatchers.IO).launch {
            delay(3000) // wait 3 seconds
            val token = authenticateJwt()
            if (token != null) {
                loginUser(userid, password, token)
            } else {
                withContext(Dispatchers.Main) {
                    loadingLayout.visibility = View.GONE
                    Toast.makeText(
                        this@LoginActivity,
                        LanguageUtils.getString(this@LoginActivity, "login.jwt_failed"),
                        Toast.LENGTH_SHORT
                    ).show()
                    loginButton.isClickable = true
                }
            }
        }
    }


    private fun saveToken(token: String) {
        val sharedPref = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        sharedPref.edit().putString("JWT_TOKEN", token).apply()
    }
}