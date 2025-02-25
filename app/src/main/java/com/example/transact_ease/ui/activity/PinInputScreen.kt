package com.example.transact_ease.ui.activity

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.text.InputType
import android.view.View
import android.widget.Button
import android.widget.EditText
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class PinInputScreen : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pin_input_screen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val PIN = findViewById<EditText>(R.id.PIN)
        PIN.setRawInputType(Configuration.KEYBOARD_12KEY or InputType.TYPE_NUMBER_FLAG_DECIMAL)

        val buttonIds = listOf(
            R.id.zero, R.id.one, R.id.two, R.id.three, R.id.four, R.id.five,
            R.id.six, R.id.seven, R.id.eight, R.id.nine
        )
        fun appendNumber(number: String) {
            val currentText = StringBuilder(PIN.text.toString())
            currentText.append(number)
            PIN.setText(currentText.toString())
            PIN.setSelection(PIN.text.length)
        }

        for (i in buttonIds.indices) {
            val button = findViewById<Button>(buttonIds[i])
            button.setOnClickListener {
                appendNumber(i.toString())  // Append the number corresponding to the button index
            }
        }

        val cancel = findViewById<Button>(R.id.cancel)
        cancel.setOnClickListener {
            val currentText = PIN.text.toString()
            if (currentText.isNotEmpty()) {
                PIN.setText(currentText.substring(0, currentText.length - 1))
                PIN.setSelection(PIN.text.length)
            }
        }
    }

    fun onProceedButtonClicked(view: View) {
        val intent = Intent(this@PinInputScreen, PaymentProcessing::class.java)
        startActivity(intent)
        finish()
    }
    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@PinInputScreen, DashboardActivity::class.java)
        startActivity(intent)
        finish()
    }
}