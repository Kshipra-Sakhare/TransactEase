package com.example.transact_ease.ui.activity

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import android.telephony.SmsManager
import android.text.Editable
import android.text.TextWatcher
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

    // Permission launcher for SMS
    private val smsPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            Toast.makeText(this, "SMS permission granted", Toast.LENGTH_SHORT).show()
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

        // Initially disable buttons
        binding.btnSubmit.isEnabled = false
        binding.btnResendOTP.isEnabled = false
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
            // If permission is already granted, execute the provided action
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.SEND_SMS
            ) == PackageManager.PERMISSION_GRANTED -> {
                onPermissionGranted()
            }
            // Show rationale only if the user has denied previously but hasn't selected "Don't ask again"
            shouldShowRequestPermissionRationale(Manifest.permission.SEND_SMS) -> {
                showSMSPermissionRationaleDialog()
            }
            else -> {
                // Directly request permission if it's the first time or "Don't ask again" is not checked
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
                    // Show system permission dialog
                    requestSMSPermission()
                } else {
                    // Redirect to App Settings if "Don't ask again" was selected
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
                // Navigate to confirm new password activity
                // Implement your navigation logic here
                val intent = Intent(this, ConfirmNewPassword::class.java)
                startActivity(intent)
                Toast.makeText(this, "OTP Verified", Toast.LENGTH_SHORT).show()
            } else {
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

            // Split long SMS if needed
            val parts = smsManager.divideMessage(smsMessage)
            smsManager.sendMultipartTextMessage(
                "+91$mobileNumber",  // Modify prefix as needed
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