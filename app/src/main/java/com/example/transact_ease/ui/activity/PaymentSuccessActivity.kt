package com.example.transact_ease.ui.activity

import android.animation.Animator
import android.animation.ValueAnimator
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class PaymentSuccessActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_payment_success)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val checkIcon = findViewById<ImageView>(R.id.check_icon)
        val successText = findViewById<TextView>(R.id.successful)
        val amount = findViewById<TextView>(R.id.amount)

        amount.text = intent.getStringExtra("Amount")?:"N/A"

        
        // Scale animation for check icon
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
                    // Show the text after animation
                    successText.animate()
                        .alpha(1f)
                        .setDuration(500) // 0.5 seconds fade-in
                        .start()
                }

                override fun onAnimationCancel(animation: Animator) {}
                override fun onAnimationRepeat(animation: Animator) {}
            })
        }
        scaleAnimator.start()

        Handler(Looper.getMainLooper()).postDelayed({
            val amount = amount.text.toString()

            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionAmount", amount) // Pass the correct amount value
            startActivity(intent)
            finish() // Close the current activity
        }, 3000)

    }



}