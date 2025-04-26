package com.example.transact_ease.ui.activities.payments

import android.content.Intent
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.ui.activities.DashboardActivity
import com.example.transact_ease.ui.activities.viewReceipt
import com.example.transact_ease.utils.LanguageUtils
import java.util.Locale

class PaymentFailureActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var messageToSpeak: String
    private var transactionId: String=""
    val TAG = "TransactEase"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment_failure)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        applyTranslations()

        tts = TextToSpeech(this, this)

        val transactionAmount = intent.getStringExtra("transactionAmount")
        transactionId = intent.getStringExtra("transactionId").toString()

        val tvTransactionAmount = findViewById<TextView>(R.id.tvTransactionAmount)
        tvTransactionAmount.text = transactionAmount

        val tvTransactionId = findViewById<TextView>(R.id.tvTransactionId)
        tvTransactionId.text = transactionId

        val instrumentNumber = intent.getStringExtra("instrumentNumber") ?: "N/A"
        Log.d(TAG, "In payment failure activity instrument number : $instrumentNumber")
    }

    private fun applyTranslations() {
        messageToSpeak = LanguageUtils.getString(this, "payment_failure.payment_failed")
        findViewById<TextView>(R.id.appTitle).text = LanguageUtils.getString(this, "payment_failure.banner")
        findViewById<TextView>(R.id.tvPaymentFailed).text = messageToSpeak
        findViewById<TextView>(R.id.tvTransactionIdLabel).text = LanguageUtils.getString(this, "payment_failure.transaction_id_label")
        findViewById<TextView>(R.id.tvPrintReceipt).text = LanguageUtils.getString(this, "payment_failure.print_receipt")
        findViewById<TextView>(R.id.tvBackToDashboard).text = LanguageUtils.getString(this, "payment_failure.back_to_dashboard")
    }

    fun onBackToDashboardClicked(view: View) {
        startActivity(Intent(this@PaymentFailureActivity, DashboardActivity::class.java))
    }

    fun onPrintReceiptOptionClicked(view: View) {
        val intent = Intent(this@PaymentFailureActivity, viewReceipt::class.java)
        intent.putExtra("transactionId", transactionId)
        startActivity(intent)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.getDefault()) // Use device locale for TTS
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                Log.e("TTS", "Language not supported")
            } else {
                speak(messageToSpeak)
            }
        } else {
            Log.e("TTS", "Initialization failed")
        }
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onResume() {
        super.onResume()
        applyTranslations()
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}