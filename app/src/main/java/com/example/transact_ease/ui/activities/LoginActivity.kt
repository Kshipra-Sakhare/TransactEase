package com.example.transact_ease.ui.activities

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.JWT_Token.JwtRequest
import com.example.transact_ease.data.model.UserLogin.LoginRequest
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.LanguageUtils
import com.google.android.material.textfield.TextInputEditText
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException

class LoginActivity : AppCompatActivity() {

    private lateinit var loginButton: Button
    private lateinit var loadingLayout: FrameLayout
    val TAG = "TransactEase"

    // Constants for Worldline Pay API
    companion object {
        private val IS_PACKAGE_CHECK = "com.example.menusample"
        private const val CUSTOM_ACTION = "com.example.menusample.INAPPACTION" // Custom action for redirection
        private const val CONFIGURATION = 1003 // Action ID for configuration
        private const val ACTIVATION = 1002 // Action ID for terminal activation
        private const val ACTION = "inApp" // Action parameter
        private const val PACKAGE_NAME = "com.example.transact_ease" // Your app's package name
        private var network_status: Boolean = false
    }

    // For POS terminal integration
    private lateinit var someActivityResultLauncher: ActivityResultLauncher<Intent>
    private var isPosDevice = false
    private var terminalId: String? = null
    private var merchantId: String? = null
    private var isTerminalConfigured = false
    private var userId = ""
    private var password = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_login2)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        loginButton = findViewById(R.id.btnLogin)
        loginButton.isClickable = true
        loadingLayout = findViewById(R.id.loadingOverlay)

        // Initialize the Activity Result Launcher for handling POS terminal responses
        someActivityResultLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->
            when (result.resultCode) {
                -1 -> { // RESULT_OK is -1 in Android
                    val data = result.data
                    if (data != null) {

                        val respData = data.getStringExtra("resp_data")
                        val message = data.getStringExtra("message")

                        Log.d(TAG, "Response:$respData")
                        Log.d(TAG, "Response Message:$message")

                        if (respData != null) {
                            Toast.makeText(
                                applicationContext,
                                "Result: $respData",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        if (message != null) {
                            Toast.makeText(
                                applicationContext,
                                "Result: $message",
                                Toast.LENGTH_LONG
                            ).show()
                        }

                        // Get the actionId from extras or try to determine from content
                        val actionId = data.getIntExtra("actionId", 0)

                        // Parse the JSON response data to extract TID and MID
                        if (respData != null) {
                            try {
                                val tidMatch = "\"tid\":\"(.*?)\"".toRegex().find(respData)
                                val midMatch = "\"mid\":\"(.*?)\"".toRegex().find(respData)

                                if (tidMatch != null) {
                                    terminalId = tidMatch.groupValues[1]
                                    Log.d(TAG, "Extracted TID from response: $terminalId")
                                }

                                if (midMatch != null) {
                                    merchantId = midMatch.groupValues[1]
                                    Log.d(TAG, "Extracted MID from response: $merchantId")
                                }

                                // Check for activation result
                                val activationMatch = "\"activation\":\"(.*?)\"".toRegex().find(respData)
                                if (activationMatch != null) {
                                    val activationMsg = activationMatch.groupValues[1]
                                    if (activationMsg.contains("successfully", ignoreCase = true)) {
                                        isTerminalConfigured = true
                                        Log.d(TAG, "Terminal activation confirmed successful")
                                    }
                                }
                            } catch (e: Exception) {
                                Log.e(TAG, "Error parsing JSON response: ${e.message}")
                            }
                        }

                        if (actionId == ACTIVATION || respData?.contains("activation") == true) {
                            // Terminal activation response
                            Log.d(TAG, "Terminal activation completed. TID: $terminalId")
                            isTerminalConfigured = true

                            // Proceed with login after successful terminal activation
                            proceedWithLogin()
                        } else if (actionId == CONFIGURATION || respData?.contains("mid") == true) {
                            // MID/TID Configuration response
                            Log.d(TAG, "Terminal configuration completed. MID: $merchantId, TID: $terminalId")

                            // After configuration, proceed with terminal activation if we have a TID
                            if (terminalId != null && terminalId!!.isNotEmpty()) {
                                onClickTerminalActivation()
                            } else {
                                Log.e(TAG, "No terminal ID received from configuration")
                                Toast.makeText(applicationContext, "Terminal configuration failed: No TID", Toast.LENGTH_LONG).show()
                                resetLoginButton()
                            }
                        } else {
                            // Unrecognized response
                            Log.w(TAG, "Unrecognized response type. Attempting to continue with login.")
                            proceedWithLogin()
                        }
                    } else {
                        Log.e(TAG, "No data returned from terminal operation")
                        Toast.makeText(applicationContext, "Terminal operation returned no data", Toast.LENGTH_LONG).show()
                        resetLoginButton()
                    }
                }
                0 -> { // RESULT_CANCELED is 0 in Android
                    Log.e(TAG, "Terminal operation was cancelled")
                    Toast.makeText(applicationContext, "Result failed", Toast.LENGTH_LONG).show()
                    resetLoginButton()
                }
                else -> {
                    Log.e(TAG, "Terminal operation returned unexpected result code: ${result.resultCode}")
                    Toast.makeText(applicationContext, "Contact WLPAY APPLICATION", Toast.LENGTH_LONG).show()
                    resetLoginButton()
                }
            }
        }

        // Check if the device is a POS terminal
        isPosDevice = checkIfPosDevice()
        Log.d(TAG, "Device is POS terminal: $isPosDevice")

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

    //Check if the current device is a POS device
    private fun checkIfPosDevice(): Boolean {
        // Method 1: Check for the presence of the Worldline Pay app
        val isWorldlineInstalled = isPackageInstalled(IS_PACKAGE_CHECK)

        return isWorldlineInstalled
    }

    //Check if a package is installed
    private fun isPackageInstalled(packageName: String): Boolean {
        return try {
            packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }
    }

    //Configuration API for MID and TID
    private fun onClickConfigure() {
        if (isPackageInstalled(IS_PACKAGE_CHECK)) {
            val intent = Intent()
            intent.action = CUSTOM_ACTION
            intent.putExtra("actionId", CONFIGURATION)
            intent.putExtra("action", ACTION)
            intent.putExtra("package", PACKAGE_NAME)
            someActivityResultLauncher.launch(intent)
            Log.d(TAG, "Launching terminal configuration")
        } else {
            Log.e(TAG, "Worldline Pay app not installed")
            Toast.makeText(this, "Please Install WLPAY Application", Toast.LENGTH_SHORT).show()
            resetLoginButton()
        }
    }

    //Terminal activation status API
    private fun onClickTerminalActivation() {
        Log.d(TAG, "Initiating terminal activation with TID: $terminalId")

        if (network_status) {
            // Network is not available
            Log.e(TAG, "Network not available for terminal activation")
            Toast.makeText(this, "Please configure Wifi or GPRS", Toast.LENGTH_SHORT).show()
            resetLoginButton()
        } else {
            // Network is available
            if (isPackageInstalled(IS_PACKAGE_CHECK)) {
                // Safety check for terminal ID
                if (terminalId == null || terminalId!!.isEmpty()) {
                    Log.e(TAG, "Cannot activate terminal: Terminal ID is null or empty")
                    Toast.makeText(this, "Terminal ID not found, please configure first", Toast.LENGTH_SHORT).show()
                    resetLoginButton()
                    return
                }

                val intent = Intent()
                intent.action = CUSTOM_ACTION
                intent.putExtra("actionId", ACTIVATION)
                intent.putExtra("tid", terminalId)
                intent.putExtra("action", ACTION)
                intent.putExtra("package", PACKAGE_NAME)

                Log.d(TAG, "Launching terminal activation with TID: $terminalId")
                someActivityResultLauncher.launch(intent)
            } else {
                Log.e(TAG, "Worldline Pay app not installed")
                Toast.makeText(this, "Please Install WLPAY Application", Toast.LENGTH_SHORT).show()
                resetLoginButton()
            }
        }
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
                if (response.responseCode == "200") {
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

                    // Save terminal information if this is a POS device
                    if (isPosDevice && terminalId != null) {
                        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
                        sharedPref.edit {
                            putString("user_email", response.responseData.email)
                            putString("terminal_id", terminalId)
                            putString("merchant_id", merchantId)
                        }
                    } else {
                        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
                        sharedPref.edit { putString("user_email", response.responseData.email) }
                    }

                    val bgImage = findViewById<CardView>(R.id.ivLogo)
                    loadingLayout.visibility = View.GONE
                    bgImage.alpha = 0.1f

                    val welcomeMessage = if (isPosDevice) {
                        LanguageUtils.getString(
                            this@LoginActivity,
                            "login.welcome_message_pos",
                            response.responseData.fullname,
                            terminalId ?: "N/A"
                        )
                    } else {
                        LanguageUtils.getString(
                            this@LoginActivity,
                            "login.welcome_message",
                            response.responseData.fullname
                        )
                    }

                    Toast.makeText(
                        this@LoginActivity,
                        welcomeMessage,
                        Toast.LENGTH_LONG
                    ).show()

                    startActivity(Intent(this@LoginActivity, DashboardActivity::class.java))
                    finish()
                } else {
                    Toast.makeText(
                        this@LoginActivity,
                        LanguageUtils.getString(this@LoginActivity, "login.invalid_credentials"),
                        Toast.LENGTH_SHORT
                    ).show()
                }
                loginButton.isClickable = true
                loadingLayout.visibility = View.GONE
            }
        } catch (e: HttpException) {
            withContext(Dispatchers.Main) {
                loginButton.isClickable = true
                Log.d(TAG, "Login Error: HTTP ${e.code()} - ${e.message()}")
                Toast.makeText(
                    this@LoginActivity,
                    LanguageUtils.getString(this@LoginActivity, "login.login_failed"),
                    Toast.LENGTH_LONG
                ).show()
                loadingLayout.visibility = View.GONE
            }
        } catch (e: Exception) {
            loginButton.isClickable = true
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

        userId = emailInput.text.toString()
        password = passwordInput.text.toString()

        if (userId.isEmpty() || password.isEmpty()) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "login.required_fields"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        // Store credentials early so they're available for proceedWithLogin
        Log.d(TAG, "Login button clicked, storing credentials for user: $userId")

        loginButton.isClickable = false
        loadingLayout.visibility = View.VISIBLE

        // Check if running on POS device and Worldline Pay app is installed
        if (isPosDevice && isPackageInstalled(IS_PACKAGE_CHECK)) {
            Log.d(TAG, "Starting POS terminal configuration flow")
            // Start with terminal configuration
            onClickConfigure()
        } else {
            Log.d(TAG, "Starting regular login flow")
            // Regular mobile device - proceed with normal login
            proceedWithLogin()
        }
    }

    /**
     * Proceed with the normal login process
     * (Called after terminal configuration if on POS device)
     */
    private fun proceedWithLogin() {
        Log.d(TAG, "Starting login process with credentials. User ID: $userId")

        // Ensure we have user credentials before proceeding
        if (userId.isEmpty() || password.isEmpty()) {
            Log.e(TAG, "Login attempted with empty credentials")
            runOnUiThread {
                Toast.makeText(
                    this,
                    LanguageUtils.getString(this, "login.required_fields"),
                    Toast.LENGTH_SHORT
                ).show()
                resetLoginButton()
            }
            return
        }

        CoroutineScope(Dispatchers.IO).launch {
            try {
                // Show loading indicator
                withContext(Dispatchers.Main) {
                    loadingLayout.visibility = View.VISIBLE
                    loginButton.isClickable = false
                }

                // Optional delay to ensure UI updates
                delay(1000)

                // Get JWT token
                Log.d(TAG, "Requesting JWT token")
                val token = authenticateJwt()

                if (token != null) {
                    Log.d(TAG, "JWT token obtained, proceeding with login")
                    loginUser(userId, password, token)
                } else {
                    Log.e(TAG, "Failed to obtain JWT token")
                    withContext(Dispatchers.Main) {
                        loadingLayout.visibility = View.GONE
                        Toast.makeText(
                            this@LoginActivity,
                            LanguageUtils.getString(this@LoginActivity, "login.jwt_failed"),
                            Toast.LENGTH_SHORT
                        ).show()
                        resetLoginButton()
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error in login process: ${e.message}")
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@LoginActivity,
                        "Login error: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                    resetLoginButton()
                }
            }
        }
    }

    //Reset login button state
    private fun resetLoginButton() {
        runOnUiThread {
            loginButton.isClickable = true
            loadingLayout.visibility = View.GONE
        }
    }

    private fun saveToken(token: String) {
        val sharedPref = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        sharedPref.edit().putString("JWT_TOKEN", token).apply()
    }
}