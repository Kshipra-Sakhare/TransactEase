package com.example.transact_ease.ui.activity

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.text.InputType
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.ui.payments.QRPaymentActivity

class PaymentActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val amount = findViewById<EditText>(R.id.amountText)  // Change to EditText
        amount.setRawInputType(Configuration.KEYBOARD_12KEY or InputType.TYPE_NUMBER_FLAG_DECIMAL)

        val buttonIds = listOf(
            R.id.zero, R.id.one, R.id.two, R.id.three, R.id.four, R.id.five,
            R.id.six, R.id.seven, R.id.eight, R.id.nine
        )
        fun appendNumber(number: String) {
            val currentText = StringBuilder(amount.text.toString())
            currentText.append(number)
            amount.setText(currentText.toString())  // Use setText instead of setting amount.text
            amount.setSelection(amount.text.length)  // Now you can use setSelection
        }

        for (i in buttonIds.indices) {
            val button = findViewById<Button>(buttonIds[i])
            button.setOnClickListener {
                appendNumber(i.toString())  // Append the number corresponding to the button index
            }
        }

        val cancel = findViewById<Button>(R.id.cancel)
        cancel.setOnClickListener {
            val currentText = amount.text.toString()
            if (currentText.isNotEmpty()) {
                amount.setText(currentText.substring(0, currentText.length - 1))
                amount.setSelection(amount.text.length)
            }
        }

        val point = findViewById<Button>(R.id.point)
        point.setOnClickListener {
            if (!amount.text.contains(".")) {
                amount.text = amount.text.append(".")
            }
        }
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this@PaymentActivity,DashboardActivity::class.java))
    }

    fun onProceedButtonClicked(view: View) {
        val amount = findViewById<EditText>(R.id.amountText)
        val amountText = amount.text.toString().trim()

        if (amountText.isEmpty()) {
            // Show a warning message if no input is provided
            Toast.makeText(this, "Please enter an amount before proceeding", Toast.LENGTH_SHORT).show()
        } else {
            Log.d("PaymentActivity", "Proceed button clicked, starting Category Selection List: $amountText")
            val intent = Intent(this@PaymentActivity, Select_Payment_Option::class.java)
            intent.putExtra("Amount", amountText)
            startActivity(intent)
        }
    }
}