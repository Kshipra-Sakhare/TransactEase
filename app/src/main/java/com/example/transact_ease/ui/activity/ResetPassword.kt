package com.example.transact_ease.ui.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import android.telephony.SmsManager
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.databinding.ActivityResetPasswordBinding
import kotlin.random.Random

class ResetPassword : AppCompatActivity() {
    private lateinit var binding: ActivityResetPasswordBinding
    private var generatedOTP: String = ""
    private lateinit var countDownTimer: CountDownTimer
    private var otpEditTexts: List<EditText> = listOf()
    private var isOTPVerified = false

    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "SMS permission granted", Toast.LENGTH_SHORT).show()
            if (validateMobileNumber()) {
                generateAndSendOTP()
                startTimer()
                binding.btnResendOTP.isEnabled = false
                binding.btnSendOTP.isEnabled = false
            }
        } else {
            showSMSPermissionRationaleDialog()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityResetPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupWindowInsets()
        setupOTPEditTexts()
        setupClickListeners()

        // Clear all fields when activity is created
        clearAllFields()

        binding.btnSubmit.isEnabled = false
        binding.btnResendOTP.isEnabled = false
    }

    override fun onResume() {
        super.onResume()

        // Check if we're coming back from ResetNewPassword activity
        if (isFinishing.not()) {
            clearAllFields()
        }
    }

    private fun clearAllFields() {
        // Clear mobile number
        binding.etMobile.text?.clear()

        // Clear OTP fields
        otpEditTexts.forEach { it.text?.clear() }

        // Reset timer text
        binding.tvTimer.text = "00:00"

        // Reset flags and buttons
        isOTPVerified = false
        binding.btnSubmit.isEnabled = false
        binding.btnResendOTP.isEnabled = false
        binding.btnSendOTP.isEnabled = true

        // Clear generated OTP
        generatedOTP = ""

        // Cancel any running timer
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

    private fun checkSMSPermission(onPermissionGranted: () -> Unit) {
        when {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED -> {
                onPermissionGranted()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS) -> {
                showSMSPermissionRationaleDialog()
            }
            else -> {
                requestSMSPermission()
            }
        }
    }

    private fun requestSMSPermission() {
        smsPermissionLauncher.launch(Manifest.permission.SEND_SMS)
    }

    private fun showSMSPermissionRationaleDialog() {
        AlertDialog.Builder(this)
            .setTitle("SMS Permission Required")
            .setMessage("This app needs SMS permission to send OTP. Without this, you cannot reset your password.")
            .setPositiveButton("Request Permission") { _, _ ->
                if (shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS)) {
                    requestSMSPermission()
                } else {
                    openOptionsMenu()
                }
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
                Toast.makeText(
                    this,
                    "Cannot proceed without SMS permission",
                    Toast.LENGTH_LONG
                ).show()
            }
            .create()
            .show()
    }

    private fun setupOTPEditTexts() {
        otpEditTexts = listOf(
            binding.etOtp1, binding.etOtp2, binding.etOtp3,
            binding.etOtp4, binding.etOtp5, binding.etOtp6
        )

        otpEditTexts.forEachIndexed { index, editText ->
            editText.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) {
                    if (s?.length == 1 && index < otpEditTexts.size - 1) {
                        otpEditTexts[index + 1].requestFocus()
                    } else if (s?.length == 0 && index > 0) {
                        otpEditTexts[index - 1].requestFocus()
                    }
                    checkOTPCompletion()
                }
            })
        }
    }

    private fun checkOTPCompletion() {
        val enteredOTP = otpEditTexts.joinToString("") { it.text.toString() }
        if (enteredOTP.length == 6) {
            validateOTP()
        }
    }

    private fun setupClickListeners() {
        binding.btnSendOTP.setOnClickListener {
            if (validateMobileNumber()) {
                checkSMSPermission {
                    generateAndSendOTP()
                    startTimer()
                    binding.btnResendOTP.isEnabled = false
                    binding.btnSendOTP.isEnabled = false
                }
            }
        }

        binding.btnResendOTP.setOnClickListener {
            if (validateMobileNumber()) {
                checkSMSPermission {
                    generateAndSendOTP()
                    startTimer()
                    binding.btnResendOTP.isEnabled = false
                    clearOTPFields()
                }
            }
        }

        binding.btnSubmit.setOnClickListener {
            if (isOTPVerified) {
                try {
                    val intent = Intent(this, ResetNewPassword::class.java).apply {
                        putExtra("mobile_number", binding.etMobile.text.toString())
                    }
                    Log.d("ResetPassword", "Attempting to start ResetNewPassword activity")
                    startActivity(intent)
                    Log.d("ResetPassword", "Successfully started ResetNewPassword activity")
                } catch (e: Exception) {
                    Log.e("ResetPassword", "Error starting ResetNewPassword activity", e)
                    Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                }
            } else {
                Log.d("ResetPassword", "OTP not verified yet")
                Toast.makeText(this, "Please verify OTP first", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCancel.setOnClickListener {
            finish()
        }
    }

    private fun clearOTPFields() {
        otpEditTexts.forEach { it.text.clear() }
        otpEditTexts[0].requestFocus()
        binding.btnSubmit.isEnabled = false
        isOTPVerified = false
    }

    private fun validateMobileNumber(): Boolean {
        val mobileNumber = binding.etMobile.text.toString()
        return if (mobileNumber.length == 10 && mobileNumber.all { it.isDigit() }) {
            true
        } else {
            binding.etMobile.error = "Please enter a valid 10-digit mobile number"
            false
        }
    }

    private fun generateAndSendOTP() {
        generatedOTP = Random.nextInt(100000, 999999).toString()
        val mobileNumber = binding.etMobile.text.toString()

        try {
            val smsMessage = "Your OTP for password reset is: $generatedOTP. Valid for 1 minute."
            val smsManager = SmsManager.getDefault()

            val parts = smsManager.divideMessage(smsMessage)
            smsManager.sendMultipartTextMessage(
                "+91$mobileNumber",
                null,
                parts,
                null,
                null
            )

            Toast.makeText(this, "OTP sent successfully!", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Failed to send OTP: ${e.localizedMessage}",
                Toast.LENGTH_LONG
            ).show()
            e.printStackTrace()
        }
    }

    private fun startTimer() {
        if (::countDownTimer.isInitialized) {
            countDownTimer.cancel()
        }

        countDownTimer = object : CountDownTimer(60000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val seconds = millisUntilFinished / 1000
                binding.tvTimer.text = String.format("%02d:%02d", seconds / 60, seconds % 60)
            }

            override fun onFinish() {
                binding.tvTimer.text = "00:00"
                binding.btnResendOTP.isEnabled = true
                Toast.makeText(
                    this@ResetPassword,
                    "OTP expired. Click Resend OTP to get a new one.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }.start()
    }

    private fun validateOTP() {
        val enteredOTP = otpEditTexts.joinToString("") { it.text.toString() }
        if (enteredOTP == generatedOTP) {
            isOTPVerified = true
            binding.btnSubmit.isEnabled = true
            Toast.makeText(this, "OTP verified successfully!", Toast.LENGTH_SHORT).show()
        } else {
            isOTPVerified = false
            binding.btnSubmit.isEnabled = false
            Toast.makeText(this, "Invalid OTP, please try again", Toast.LENGTH_SHORT).show()
            clearOTPFields()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::countDownTimer.isInitialized) {
            countDownTimer.cancel()
        }
    }
}