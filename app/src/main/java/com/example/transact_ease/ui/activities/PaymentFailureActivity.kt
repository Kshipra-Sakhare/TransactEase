package com.example.transact_ease.ui.activities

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
import java.util.Locale

class PaymentFailureActivity : AppCompatActivity(),TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private var messageToSpeak: String = "Payment Failed"
    private lateinit var transactionID : String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment_failure)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tts = TextToSpeech(this, this)

        val transactionAmount=intent.getStringExtra("transactionAmount")
        val transactionId=intent.getStringExtra("transactionId")
        
        val tvTransactionAmount=findViewById<TextView>(R.id.tvTransactionAmount)
        tvTransactionAmount.text=transactionAmount

        val tvTransactionId=findViewById<TextView>(R.id.tvTransactionId)
        tvTransactionId.text=transactionId
        transactionID= transactionId.toString()

        val instrumentnumber = intent.getStringExtra("instrumentNumber") ?: "N/A"
        Log.d("TRANSACTEASE", "In payment failure activity instrument number : $instrumentnumber")
    }

    fun onBackToDashboardClicked(view: View) {
        startActivity(Intent(this@PaymentFailureActivity,DashboardActivity::class.java))
    }

    fun onPrintReceiptOptionClicked(view: View) {
        val intent=Intent(this@PaymentFailureActivity,viewReceipt::class.java)
        intent.putExtra("transactionId",transactionID)
        startActivity(intent)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.US)

            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                println("TTS: Language not supported")
            } else {
                // Speak only after TTS is initialized
                speak(messageToSpeak)
            }
        } else {
            println("TTS: Initialization failed")
        }
    }

    private fun speak(text: String) {
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onDestroy() {
        if (::tts.isInitialized) {
            tts.stop()
            tts.shutdown()
        }
        super.onDestroy()
    }
}