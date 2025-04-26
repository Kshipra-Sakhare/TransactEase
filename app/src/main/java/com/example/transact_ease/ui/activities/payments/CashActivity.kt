package com.example.transact_ease.ui.activities.payments

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.ui.activities.DashboardActivity
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.LanguageUtils
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class CashActivity : AppCompatActivity() {

    private lateinit var proceedButton: Button
    private lateinit var languageManager: LanguageManager
    private lateinit var timerTextView: TextView
    private lateinit var amountPayableTextView: TextView
    private lateinit var amountEnteredEditText: TextInputEditText
    private lateinit var changeToReturnTextView: TextView
    private var countDownTimer: CountDownTimer? = null

    val TAG = "TransactEase"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cash)

        // Initialize language manager
        languageManager = LanguageManager(this)

        // Setup window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize UI components
        initializeViews()

        // Update UI with translated text
        updateUITexts()

        // Handle back button clicks
        findViewById<ImageButton>(R.id.backButton).setOnClickListener {
            onBackButtonClicked(it)
        }

        // Retrieve the payable amount passed via intent
        val amountPayable = intent.getStringExtra("Amount")?.toDoubleOrNull() ?: 0.0
        amountPayableTextView.text = "₹ %.2f".format(amountPayable)

        // Setup text change listener for amount input
        setupAmountChangeListener(amountPayable)

        // Start countdown timer
        startCountdownTimer()
    }

    private fun initializeViews() {
        proceedButton = findViewById(R.id.proceedButton)
        timerTextView = findViewById(R.id.timer)
        amountPayableTextView = findViewById(R.id.amount_payable)

        // Get the TextInputEditText from inside the TextInputLayout
        val textInputLayout = findViewById<TextInputLayout>(R.id.amount_input_layout)
        amountEnteredEditText = textInputLayout.findViewById(R.id.amount_enter_by_recipient)

        changeToReturnTextView = findViewById(R.id.change_returned)
    }

    private fun setupAmountChangeListener(amountPayable: Double) {
        amountEnteredEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                try {
                    val enteredAmount = s.toString().toDoubleOrNull() ?: 0.0
                    val change = enteredAmount - amountPayable

                    // Format with currency symbol and color based on value
                    val formattedChange = "₹ %.2f".format(change)
                    changeToReturnTextView.text = formattedChange

                    // Set text color based on whether change is positive or negative
                    if (change >= 0) {
                        changeToReturnTextView.setTextColor(ContextCompat.getColor(this@CashActivity, R.color.green))
                    } else {
                        changeToReturnTextView.setTextColor(ContextCompat.getColor(this@CashActivity, R.color.red))
                    }
                } catch (e: Exception) {
                    Log.e(TAG, "Error calculating change: ${e.message}")
                }
            }
        })
    }

    private fun startCountdownTimer() {
        countDownTimer = object : CountDownTimer(120000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                timerTextView.text = String.format("%02d:%02d", minutes, seconds)

                // Add visual indication when time is running low (less than 30 seconds)
                if (millisUntilFinished < 30000) {
                    timerTextView.setTextColor(ContextCompat.getColor(this@CashActivity, R.color.red))
                }
            }

            override fun onFinish() {
                timerTextView.text = "00:00"
                timerTextView.setTextColor(ContextCompat.getColor(this@CashActivity, R.color.red))
                Toast.makeText(
                    this@CashActivity,
                    LanguageUtils.getString(this@CashActivity, "cash_activity.timer_expired"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        countDownTimer?.start()
    }

    fun onSubmitButtonClicked(view: View) {
        try {
            val recipientAmount = amountEnteredEditText.text.toString().trim()
            val payableAmount = amountPayableTextView.text.toString().trim().replace(Regex("[₹,]"), "")

            if (recipientAmount.isEmpty()) {
                showError(LanguageUtils.getString(this, "cash_activity.empty_amount"))
                return
            }

            if (payableAmount.isEmpty()) {
                showError(LanguageUtils.getString(this, "cash_activity.no_payable_amount"))
                return
            }

            val recipientAmountValue = recipientAmount.toDoubleOrNull()
            val payableAmountValue = payableAmount.toDoubleOrNull()

            if (recipientAmountValue == null || payableAmountValue == null) {
                showError(LanguageUtils.getString(this, "cash_activity.invalid_amount"))
                return
            }

            if (recipientAmountValue >= payableAmountValue) {
                // Cancel/disable the timer when proceeding with payment
                stopTimer()
                proceedToPayment(payableAmountValue)
            } else {
                showError(LanguageUtils.getString(this, "cash_activity.insufficient_amount"))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Payment processing error: ${e.message}", e)
            showError(LanguageUtils.getString(this, "cash_activity.error", e.message ?: "Unknown"))
        }
    }

    // New method to stop the timer
    private fun stopTimer() {
        countDownTimer?.cancel()
        countDownTimer = null
        // Optional: freeze the timer display at its current value
        // or set it to a specific message indicating payment is processing
        timerTextView.setTextColor(ContextCompat.getColor(this, R.color.green))
    }

    private fun proceedToPayment(payableAmount: Double) {
        proceedButton.isEnabled = false
        proceedButton.alpha = 0.5f

        Log.d(TAG, "Proceed button clicked, starting PaymentProcessing: $payableAmount")
        val intent = Intent(this@CashActivity, PaymentProcessing::class.java)
        intent.putExtra("PAYMENT_MODE", "Cash")
        intent.putExtra("transactionAmount", payableAmount.toString())
        startActivity(intent)
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish() // Close this activity when going back
    }

    private fun updateUITexts() {
        findViewById<TextView>(R.id.paying_cash).text =
            LanguageUtils.getString(this, "cash_activity.paying_cash")
        findViewById<TextView>(R.id.amount_payable_by_customer).text =
            LanguageUtils.getString(this, "cash_activity.amount_payable_label")
        findViewById<TextView>(R.id.amount_paid_by_customer).text =
            LanguageUtils.getString(this, "cash_activity.amount_paid_label")
        findViewById<TextInputLayout>(R.id.amount_input_layout).hint =
            LanguageUtils.getString(this, "cash_activity.enter_amount_hint")
        findViewById<TextView>(R.id.change_to_be_returned).text =
            LanguageUtils.getString(this, "cash_activity.change_returned_label")
        findViewById<Button>(R.id.proceedButton).text =
            LanguageUtils.getString(this, "cash_activity.proceed")
    }

    override fun onDestroy() {
        super.onDestroy()
        // Cancel the timer when activity is destroyed to prevent memory leaks
        countDownTimer?.cancel()
    }
}