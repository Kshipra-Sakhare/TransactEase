package com.example.transact_ease.ui.activities

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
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
import com.example.transact_ease.data.model.UserLogin.UserResponse
import com.example.transact_ease.data.model.Payment_Create.Headers
import com.example.transact_ease.data.model.Payment_Create.Party
import com.example.transact_ease.data.model.Payment_Create.PartyDetails
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateRequest
import com.example.transact_ease.data.model.Payment_Create.PaymentCreateResponse
import com.example.transact_ease.data.model.Payment_Create.Transaction_Create
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.TransactionUtils
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter
import kotlin.random.Random

class PinInputScreen : AppCompatActivity() {
    val TAG = "TransactEase"
    private lateinit var instrumentNumber: String
    private lateinit var transactionAmount: String
    private lateinit var PIN:EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_pin_input_screen)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        instrumentNumber= intent.getStringExtra("instrumentNumber").toString()
        transactionAmount=intent.getStringExtra("transactionAmount").toString()

        PIN = findViewById(R.id.PIN)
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
                appendNumber(i.toString())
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

        val pis = findViewById<TextView>(R.id.amount_pis)
        pis.text = pis.text.toString()+transactionAmount
    }

    fun onProceedButtonClicked(view: View) {
        val intent=Intent(this@PinInputScreen, PaymentProcessing::class.java)
        intent.putExtra("instrumentNumber",instrumentNumber)
        intent.putExtra("PAYMENT_MODE","IzzyPay SmartCard")
        intent.putExtra("transactionAmount",transactionAmount)
        intent.putExtra("PIN",PIN.text.toString())
        startActivity(intent)
        finish()
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this@PinInputScreen, Select_Payment_Option::class.java))
        finish()
    }
}
