package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.ui.activities.payments.PaymentActivity
import com.example.transact_ease.utils.LanguageUtils

class Category_Selection : AppCompatActivity() {
    val TAG = "TransactEase"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category_selection)

        // Update UI with translations
        updateUITexts()

        // Set up window insets for edge-to-edge
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize buttons
        val hospital: Button = findViewById(R.id.category1)
        val education: Button = findViewById(R.id.category2)
        val ecommerce: Button = findViewById(R.id.category3)
        val category4: Button = findViewById(R.id.category4)
        val other: Button = findViewById(R.id.category5)

        // Set click listeners for buttons
        hospital.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d(TAG, "Amount: $amt")
            val intent = Intent(this@Category_Selection, PaymentActivity::class.java)
            intent.putExtra("Amount", amt)
            intent.putExtra("Category", "category1")
            startActivity(intent)
        }
        education.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d(TAG, "Amount: $amt")
            val intent = Intent(this@Category_Selection, PaymentActivity::class.java)
            intent.putExtra("Amount", amt)
            intent.putExtra("Category", "category2")
            startActivity(intent)
        }
        ecommerce.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d(TAG, "Amount: $amt")
            val intent = Intent(this@Category_Selection, PaymentActivity::class.java)
            intent.putExtra("Amount", amt)
            intent.putExtra("Category", "category3")
            startActivity(intent)
        }
        category4.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d(TAG, "Amount: $amt")
            val intent = Intent(this@Category_Selection, PaymentActivity::class.java)
            intent.putExtra("Amount", amt)
            intent.putExtra("Category", "category 4")
            startActivity(intent)
        }
        other.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d(TAG, "Amount: $amt")
            val intent = Intent(this@Category_Selection, PaymentActivity::class.java)
            intent.putExtra("Amount", amt)
            intent.putExtra("Category", "category5")
            startActivity(intent)
        }
    }

    private fun updateUITexts() {
        // Update UI elements with translated text
        findViewById<TextView>(R.id.select_title).text = LanguageUtils.getString(this, "category_selection.title")
        findViewById<Button>(R.id.category1).text = LanguageUtils.getString(this, "category_selection.category1")
        findViewById<Button>(R.id.category2).text = LanguageUtils.getString(this, "category_selection.category2")
        findViewById<Button>(R.id.category3).text = LanguageUtils.getString(this, "category_selection.category3")
        findViewById<Button>(R.id.category4).text = LanguageUtils.getString(this, "category_selection.category4")
        findViewById<Button>(R.id.category5).text = LanguageUtils.getString(this, "category_selection.category5")
    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@Category_Selection, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}