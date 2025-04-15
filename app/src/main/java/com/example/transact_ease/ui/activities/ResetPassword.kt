package com.example.transact_ease.ui.activities

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.OTPModels.OTPRequest
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.data.model.UserLogin.UserResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.LanguageUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ResetPassword : AppCompatActivity() {
    private lateinit var countDownTimer: CountDownTimer
    private lateinit var etMobile: TextView
    private lateinit var tvTimer: TextView
    private lateinit var btnSubmit: Button
    private lateinit var btnCancel: Button
    private lateinit var btnSendOTP: Button
    private lateinit var btnResendOTP: Button
    private lateinit var tvResetPassword: TextView
    private lateinit var tvMobileLabel1: TextView
    private lateinit var tvMobileLabel2: TextView
    private var generatedOtp: String? = null
    private var generatedRequestID: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_reset_password)

        initializeViews()
        setupWindowInsets()
        setupClickListeners()
        setupOtpAutoMove()
        clearAllFields()
        updateUITexts() // Update UI with translations

        val userProfile = ResponseData.getFromPreferences(this)
        if (userProfile != null) {
            etMobile.text = userProfile.phonenumber
        }
    }

    private fun initializeViews() {
        etMobile = findViewById(R.id.tvMobileNumber)
        tvTimer = findViewById(R.id.tvTimer)
        btnSubmit = findViewById(R.id.btnSubmit)
        btnCancel = findViewById(R.id.btnCancel)
        btnSendOTP = findViewById(R.id.btnSendOTP)
        btnResendOTP = findViewById(R.id.btnResendOTP)
        tvResetPassword = findViewById(R.id.tvResetPassword)
        tvMobileLabel1 = findViewById(R.id.tvMobileLabel1)
        tvMobileLabel2 = findViewById(R.id.tvMobileLabel2)
    }

    private fun updateUITexts() {
        // Update UI elements with translated text
        tvResetPassword.text = LanguageUtils.getString(this, "reset_password.title")
        tvMobileLabel1.text = LanguageUtils.getString(this, "reset_password.request_security_code")
        tvMobileLabel2.text = LanguageUtils.getString(this, "reset_password.request_security_code_whatsapp")
        btnSendOTP.text = LanguageUtils.getString(this, "reset_password.send_otp")
        btnResendOTP.text = LanguageUtils.getString(this, "reset_password.resend_otp")
        btnSubmit.text = LanguageUtils.getString(this, "reset_password.submit")
        btnCancel.text = LanguageUtils.getString(this, "reset_password.cancel")
    }

    override fun onResume() {
        super.onResume()
        if (!isFinishing) {
            clearAllFields()
            updateUITexts() // Refresh translations on resume
        }
    }

    private fun clearAllFields() {
        tvTimer.text = "00:00"
        generatedOtp = null
        generatedRequestID = null

        if (::countDownTimer.isInitialized) {
            countDownTimer.cancel()
        }
    }

    override fun onBackPressed() {
        clearAllFields()
        super.onBackPressed()
    }

    private fun setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun setupClickListeners() {
        btnCancel.setOnClickListener {
            if (::countDownTimer.isInitialized) {
                countDownTimer.cancel()
            }
            finish()
        }
    }

    private fun startTimer() {
        if (::countDownTimer.isInitialized) {
            countDownTimer.cancel()
        }

        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                tvTimer.text = String.format("%02d:%02d", seconds / 60, seconds % 60)
            }

            override fun onFinish() {
                tvTimer.text = "00:00"
                Toast.makeText(
                    this@ResetPassword,
                    LanguageUtils.getString(this@ResetPassword, "reset_password.timer_finished"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }.start()
    }

    private fun validateMobileNumber(): Boolean {
        val mobileNumber = etMobile.text.toString()
        return if (mobileNumber.length == 10 && mobileNumber.all { it.isDigit() }) {
            true
        } else {
            false
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::countDownTimer.isInitialized) {
            countDownTimer.cancel()
        }
    }

    fun onSendOTPButtonClicked(view: View) {
        view.visibility = View.GONE
        getOTPOnScreen()
    }

    private fun getOTPOnScreen() {
        val mobileNumber = etMobile.text.toString()
        val userProfile = ResponseData.getFromPreferences(this)
        val userId = userProfile!!.username

        if (!validateMobileNumber()) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "reset_password.invalid_mobile_number"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        startTimer()

        val requestId = generateRequestId()
        val otp = generateOTP()

        val otpRequest = OTPRequest(
            requestid = requestId,
            otp = otp,
            userid = userId,
            mobilenumber = mobileNumber,
            purpose = "Mobile Number Verification",
            enteredotp = "",
            createdby = "Test@mail.com",
            placeholder = userId,
            templateId = 11
        )

        Log.d("API_RESPONSE", otpRequest.toString())
        sendOTPRequest(otpRequest)
    }

    private fun generateRequestId(): String {
        generatedRequestID = (1000..9999).random().toString()
        return generatedRequestID!!
    }

    private fun generateOTP(): String {
        generatedOtp = (100000..999999).random().toString()
        return generatedOtp!!
    }

    private fun getJwtToken(): String? {
        val sharedPref = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        return sharedPref.getString("JWT_TOKEN", null)
    }

    private fun sendOTPRequest(otpRequest: OTPRequest) {
        val apiService = RetrofitClient.instance

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jwtToken: String? = getJwtToken()

                if (jwtToken != null) {
                    Log.d("JWT Token", jwtToken)
                }

                if (jwtToken == null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@ResetPassword,
                            LanguageUtils.getString(this@ResetPassword, "reset_password.jwt_token_not_found"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                val response = apiService.sendWhatsAppOTP("Bearer $jwtToken", otpRequest)

                withContext(Dispatchers.Main) {
                    if (response != null) {
                        Log.d("API_RESPONSE", "Full Response: $response")
                        if (response.responseCode == "0") {
                            Toast.makeText(
                                this@ResetPassword,
                                LanguageUtils.getString(this@ResetPassword, "reset_password.otp_sent_success"),
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            Toast.makeText(
                                this@ResetPassword,
                                "${LanguageUtils.getString(this@ResetPassword, "reset_password.failed")}: ${response.responseDesc}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            } catch (e: Exception) {
                Log.d("API_RESPONSE", "Error: ${e.message}")
                withContext(Dispatchers.Main) {
                    Toast.makeText(
                        this@ResetPassword,
                        "${LanguageUtils.getString(this@ResetPassword, "reset_password.error")}: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun getEnteredOTP(): String {
        val etOtp1 = findViewById<EditText>(R.id.etOtp1)
        val etOtp2 = findViewById<EditText>(R.id.etOtp2)
        val etOtp3 = findViewById<EditText>(R.id.etOtp3)
        val etOtp4 = findViewById<EditText>(R.id.etOtp4)
        val etOtp5 = findViewById<EditText>(R.id.etOtp5)
        val etOtp6 = findViewById<EditText>(R.id.etOtp6)

        return "${etOtp1.text}${etOtp2.text}${etOtp3.text}${etOtp4.text}${etOtp5.text}${etOtp6.text}"
    }

    fun validateAndProceed(view: View) {
        if (generatedRequestID == null || generatedOtp == null) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "reset_password.generate_otp_first"),
                Toast.LENGTH_SHORT
            ).show()
            return
        }

        val enteredOtp = getEnteredOTP()
        val userProfile = ResponseData.getFromPreferences(this)
        val userId = userProfile!!.username

        val otpValidationRequest = OTPRequest(
            requestid = generatedRequestID!!,
            otp = generatedOtp!!,
            userid = userId,
            mobilenumber = etMobile.text.toString(),
            purpose = "Mobile Number Verification",
            enteredotp = enteredOtp,
            createdby = "Test@mail.com",
            placeholder = userId,
            templateId = 11
        )

        validateOTPRequest(otpValidationRequest)
    }

    private fun validateOTPRequest(otpValidationRequest: OTPRequest) {
        val apiService = RetrofitClient.instance

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val jwtToken: String? = getJwtToken()

                if (jwtToken == null) {
                    withContext(Dispatchers.Main) {
                        Toast.makeText(
                            this@ResetPassword,
                            LanguageUtils.getString(this@ResetPassword, "reset_password.jwt_token_not_found"),
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    return@launch
                }

                val response = apiService.validateOTP("Bearer $jwtToken", otpValidationRequest)

                withContext(Dispatchers.Main) {
                    if (response.responseCode == "0") {
                        Toast.makeText(
                            this@ResetPassword,
                            LanguageUtils.getString(this@ResetPassword, "reset_password.otp_verified_success"),
                            Toast.LENGTH_SHORT
                        ).show()
                        val intent = Intent(this@ResetPassword, ResetNewPassword::class.java)
                        startActivity(intent)
                    } else {
                        Toast.makeText(
                            this@ResetPassword,
                            "${LanguageUtils.getString(this@ResetPassword, "reset_password.failed")}: ${response.responseDesc}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    Log.d("API_RESPONSE", "Error: ${e.message}")
                    Toast.makeText(
                        this@ResetPassword,
                        "${LanguageUtils.getString(this@ResetPassword, "reset_password.error")}: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }

    private fun setupOtpAutoMove() {
        val otpBoxes = listOf(
            findViewById<EditText>(R.id.etOtp1),
            findViewById<EditText>(R.id.etOtp2),
            findViewById<EditText>(R.id.etOtp3),
            findViewById<EditText>(R.id.etOtp4),
            findViewById<EditText>(R.id.etOtp5),
            findViewById<EditText>(R.id.etOtp6)
        )

        for (i in otpBoxes.indices) {
            otpBoxes[i].addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (s?.length == 1 && i < otpBoxes.size - 1) {
                        otpBoxes[i + 1].requestFocus()
                    } else if (s?.isEmpty() == true && i > 0) {
                        otpBoxes[i - 1].requestFocus()
                    }
                }

                override fun afterTextChanged(s: Editable?) {}
            })
        }
    }

    fun onResendOTPButtonClicked(view: View) {
        getOTPOnScreen()
    }
}