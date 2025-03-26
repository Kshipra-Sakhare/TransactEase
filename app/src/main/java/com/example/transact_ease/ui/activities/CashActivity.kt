package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.View
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class  CashActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_cash)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Get references to the views
        val amountPayableTextView = findViewById<TextView>(R.id.amount_payable)
        val amountEnteredEditText = findViewById<EditText>(R.id.amount_enter_by_recipient)
        val changeToReturnTextView = findViewById<TextView>(R.id.change_returned)
        val timerTextView = findViewById<TextView>(R.id.timer) // Timer TextView

        // Retrieve the payable amount passed via intent
        val amountPayable = intent.getStringExtra("Amount")?.toDoubleOrNull() ?: 0.0
        amountPayableTextView.text = "₹ %.2f".format(amountPayable)

        // Add a TextWatcher to dynamically calculate the change
        amountEnteredEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                val enteredAmount = s.toString().toDoubleOrNull() ?: 0.0
                val change = enteredAmount - amountPayable
                changeToReturnTextView.text = " %.2f".format(change)
            }
        })

        // Countdown Timer - Starts at 2 minutes (120,000ms) and decreases every second (1,000ms)
        val timer = object : CountDownTimer(120000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                timerTextView.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                timerTextView.text = "00:00"

            }
        }
        timer.start()
    }

    fun onSubmitButtonClicked(view: View) {
        try {
            val recipientAmountText = findViewById<EditText>(R.id.amount_enter_by_recipient)
            val payableAmountText = findViewById<TextView>(R.id.amount_payable)

            val recipientAmount = recipientAmountText.text.toString().trim()
            val payableAmount = payableAmountText.text.toString().trim().replace(Regex("[₹,]"), "") // Remove ₹ and commas

            if (recipientAmount.isEmpty()) {
                Toast.makeText(this, "Please enter an amount before proceeding", Toast.LENGTH_SHORT).show()
            } else if (payableAmount.isEmpty()) {
                Toast.makeText(this, "Payable amount is not set", Toast.LENGTH_SHORT).show()
            } else {
                val recipientAmountValue = recipientAmount.toDoubleOrNull()
                val payableAmountValue = payableAmount.toDoubleOrNull()

                if (recipientAmountValue == null || payableAmountValue == null) {
                    Toast.makeText(this, "Invalid amount entered", Toast.LENGTH_SHORT).show()
                } else if (recipientAmountValue >= payableAmountValue) {
                    Log.d("PaymentActivity", "Proceed button clicked, starting PaymentProcessing: $recipientAmountValue")
                    val intent = Intent(this@CashActivity, PaymentProcessing::class.java)
                    intent.putExtra("transactionAmount", payableAmount)
                    startActivity(intent)
                } else {
                    Toast.makeText(this, "Entered amount must be greater than or equal to the payable amount", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            Log.d("ERROR_PP", e.toString())
            Toast.makeText(this, "Error: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this,DashboardActivity::class.java))
    }

}
