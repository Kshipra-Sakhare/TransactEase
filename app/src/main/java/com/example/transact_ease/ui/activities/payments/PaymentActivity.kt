package com.example.transact_ease.ui.activities.payments

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.text.InputFilter
import android.text.InputType
import android.text.Spanned
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.ui.activities.Category_Selection
import com.example.transact_ease.ui.activities.Select_Payment_Option
import com.example.transact_ease.utils.LanguageUtils
import java.util.regex.Pattern

class PaymentActivity : AppCompatActivity() {

    // Maximum number of digits before decimal point
    private val MAX_WHOLE_DIGITS = 18
    // Maximum number of digits after decimal point
    private val MAX_DECIMAL_PLACES = 2
    // Maximum transaction amount (5 Lakhs = 500,000)
    private val MAX_TRANSACTION_AMOUNT = 500000.0
    // Minimum transaction amount
    private val MIN_TRANSACTION_AMOUNT = 1.0
    val TAG = "TransactEase"

    private lateinit var proceedButton: Button
    private lateinit var amountEditText: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        proceedButton = findViewById(R.id.proceedButton)
        amountEditText = findViewById(R.id.amountText)

        // Apply translations
        proceedButton.text = LanguageUtils.getString(this, "payment.proceed_button")
        amountEditText.hint = LanguageUtils.getString(this, "payment.amount_hint")

        proceedButton.isClickable = true

        amountEditText.setRawInputType(Configuration.KEYBOARD_12KEY or InputType.TYPE_NUMBER_FLAG_DECIMAL)

        // Set input filter to restrict input format
        amountEditText.filters = arrayOf(DecimalDigitsInputFilter(MAX_WHOLE_DIGITS, MAX_DECIMAL_PLACES))

        val buttonIds = listOf(
            R.id.zero, R.id.one, R.id.two, R.id.three, R.id.four, R.id.five,
            R.id.six, R.id.seven, R.id.eight, R.id.nine
        )

        for (i in buttonIds.indices) {
            val button = findViewById<Button>(buttonIds[i])
            button.setOnClickListener {
                appendNumberIfValid(i.toString(), amountEditText)
            }
        }

        val cancel = findViewById<Button>(R.id.cancel)
        cancel.setOnClickListener {
            val currentText = amountEditText.text.toString()
            if (currentText.isNotEmpty()) {
                amountEditText.setText(currentText.substring(0, currentText.length - 1))
                amountEditText.setSelection(amountEditText.text.length)
            }
        }

        val point = findViewById<Button>(R.id.point)
        point.setOnClickListener {
            val currentText = amountEditText.text.toString()
            if (!currentText.contains(".") && currentText.isNotEmpty()) {
                amountEditText.append(".")
                amountEditText.setSelection(amountEditText.text.length)
            } else if (currentText.isEmpty()) {
                amountEditText.append("0.")
                amountEditText.setSelection(amountEditText.text.length)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        proceedButton.isClickable = true
        // Re-apply translations in case language changed
        proceedButton.text = LanguageUtils.getString(this, "payment.proceed_button")
        amountEditText.hint = LanguageUtils.getString(this, "payment.amount_hint")
    }

    private fun appendNumberIfValid(number: String, amountField: EditText) {
        val currentText = amountField.text.toString()
        val newText = currentText + number

        // Check if adding this number would make the input invalid
        if (isValidInput(newText)) {
            // Check if adding this number would exceed the maximum transaction amount
            try {
                val newAmount = if (newText.isEmpty()) 0.0 else newText.toDouble()
                if (newAmount <= MAX_TRANSACTION_AMOUNT) {
                    amountField.append(number)
                    amountField.setSelection(amountField.text.length)
                } else {
                    Toast.makeText(this, "Amount cannot exceed ₹5,00,000", Toast.LENGTH_SHORT).show()
                }
            } catch (e: NumberFormatException) {
                // In case of parsing error, still allow typing
                amountField.append(number)
                amountField.setSelection(amountField.text.length)
            }
        }
    }

    private fun isValidInput(input: String): Boolean {
        if (input.isEmpty()) return true

        val parts = input.split(".")

        // Check whole number part length
        if (parts[0].length > MAX_WHOLE_DIGITS) return false

        // Check decimal part if it exists
        if (parts.size > 1 && parts[1].length > MAX_DECIMAL_PLACES) return false

        return true
    }

    // Custom InputFilter to restrict input format
    inner class DecimalDigitsInputFilter(private val wholeDigits: Int, private val decimalDigits: Int) : InputFilter {
        private val pattern = Pattern.compile("[0-9]*+((\\.[0-9]{0,$decimalDigits})?)||(\\.)?")

        override fun filter(
            source: CharSequence,
            start: Int,
            end: Int,
            dest: Spanned,
            dstart: Int,
            dend: Int
        ): CharSequence? {
            val replacement = source.subSequence(start, end).toString()
            val newVal = dest.subSequence(0, dstart).toString() + replacement + dest.subSequence(dend, dest.length).toString()

            // Special handling for decimal point to allow starting with decimal
            if (source == "." && dest.isEmpty()) {
                return "0."
            }

            // Validate decimal places
            val matcher = pattern.matcher(newVal)
            if (!matcher.matches()) return ""

            // Check whole number length
            val dotIndex = newVal.indexOf('.')
            if (dotIndex > -1) {
                val wholePart = newVal.substring(0, dotIndex)
                if (wholePart.length > wholeDigits) return ""
            } else if (newVal.length > wholeDigits) {
                return ""
            }

            return null
        }
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this@PaymentActivity, Category_Selection::class.java))
    }

    fun onProceedButtonClicked(view: View) {
        val amountText = amountEditText.text.toString().trim()

        if (amountText.isEmpty()) {
            // Show a warning message if no input is provided
            Toast.makeText(this, "Please enter an amount before proceeding", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val amountValue = amountText.toDouble()

            // Check minimum transaction amount
            if (amountValue < MIN_TRANSACTION_AMOUNT) {
                Toast.makeText(this, "Minimum transaction amount is ₹1", Toast.LENGTH_SHORT).show()
                return
            }

            // Check maximum transaction amount
            if (amountValue > MAX_TRANSACTION_AMOUNT) {
                Toast.makeText(this, "Entered amount exceeds the payment limit of 5 Lakhs.", Toast.LENGTH_SHORT).show()
                return
            }

            proceedButton.isClickable = false

            // Format the amount to ensure it has at most 2 decimal places
            val formattedAmount = String.format("%.2f", amountValue)
            Log.d(TAG, "Proceed button clicked, starting Payment Option: $formattedAmount")
            val intent = Intent(this@PaymentActivity, Select_Payment_Option::class.java)
            intent.putExtra("Amount", formattedAmount)
            startActivity(intent)
        } catch (e: NumberFormatException) {
            Toast.makeText(this, "Invalid amount format", Toast.LENGTH_SHORT).show()
        }
    }
}