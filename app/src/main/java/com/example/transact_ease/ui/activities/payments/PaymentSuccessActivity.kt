package com.example.transact_ease.ui.activities.payments

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.tts.TextToSpeech
import android.util.Log
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.ui.activities.viewReceipt
import com.example.transact_ease.utils.LanguageUtils
import java.util.Locale

class PaymentSuccessActivity : AppCompatActivity(), TextToSpeech.OnInitListener {
    private lateinit var tts: TextToSpeech
    private lateinit var messageToSpeak: String
    val TAG = "TransactEase"
    private var paymentMode: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment_success)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        applyTranslations()

        val checkIcon = findViewById<ImageView>(R.id.check_icon)
        val successText = findViewById<TextView>(R.id.successful)
        val amount = findViewById<TextView>(R.id.amount)
        amount.text = intent.getStringExtra("transactionAmount") ?: "N/A"
        val transactionId = findViewById<TextView>(R.id.tvTransactionId)
        transactionId.text = intent.getStringExtra("transactionId")

        val scaleAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1000 // 1 second
            addUpdateListener { animation ->
                val scale = animation.animatedValue as Float
                checkIcon.scaleX = scale
                checkIcon.scaleY = scale
            }
            addListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animation: Animator) {
                    checkIcon.visibility = View.VISIBLE
                }

                override fun onAnimationEnd(animation: Animator) {
                    successText.animate()
                        .alpha(1f)
                        .setDuration(500)
                        .start()
                }

                override fun onAnimationCancel(animation: Animator) {}
                override fun onAnimationRepeat(animation: Animator) {}
            })
        }
        scaleAnimator.start()

        tts = TextToSpeech(this, this)

        paymentMode=intent.getStringExtra("PAYMENT_MODE")

        Handler(Looper.getMainLooper()).postDelayed({
            val transactionId = intent.getStringExtra("transactionId") ?: "N/A"
            val transactionDateTime = intent.getStringExtra("transactionDateTime") ?: "N/A"
            val intent = Intent(this, viewReceipt::class.java)
            Log.d(TAG, "received TID $transactionId")
            intent.putExtra("transactionId", transactionId)
            intent.putExtra("PAYMENT_MODE",paymentMode)
            intent.putExtra("transactionDateTime", transactionDateTime)
            startActivity(intent)
            finish()
        }, 3000)
    }

    private fun applyTranslations() {
        messageToSpeak = LanguageUtils.getString(this, "payment_success.payment_successful")
        findViewById<TextView>(R.id.appTitle).text = LanguageUtils.getString(this, "payment_success.banner")
        findViewById<TextView>(R.id.successful).text = messageToSpeak
        findViewById<TextView>(R.id.tvTransactionIdLabel).text = LanguageUtils.getString(this, "payment_success.transaction_id_label")
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts.setLanguage(Locale.getDefault())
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