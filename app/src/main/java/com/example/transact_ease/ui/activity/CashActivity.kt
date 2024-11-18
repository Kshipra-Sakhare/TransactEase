package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class CashActivity : AppCompatActivity() {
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

        // Retrieve the payable amount passed via intent
        val amountPayable = intent.getStringExtra("Amount")?.toDoubleOrNull() ?: 0.0
        amountPayableTextView.text = " %.2f".format(amountPayable)

        // Add a TextWatcher to dynamically calculate the change
        amountEnteredEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                // Parse the entered amount
                val enteredAmount = s.toString().toDoubleOrNull() ?: 0.0
                // Calculate the change
                val change = enteredAmount - amountPayable
                // Update the change TextView
                changeToReturnTextView.text = "₹ %.2f".format(change)
            }
        })
    }

    fun onSubmitButtonClicked(view: View) {
        startActivity(Intent(this@CashActivity,PaymentSuccessActivity::class.java))
    }
}
