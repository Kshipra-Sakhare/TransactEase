package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class Category_Selection : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category_selection)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        val hospital : Button =findViewById(R.id.hospital)
        val education : Button =findViewById(R.id.education)
        val ecommerce: Button =findViewById(R.id.ecommerce)
        val category4: Button =findViewById(R.id.Category4)
        val other : Button =findViewById(R.id.Other)

        hospital.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d("Amount",amt.toString())
            val intent = Intent(this@Category_Selection,PaymentActivity::class.java)
            intent.putExtra("Amount",amt)
            intent.putExtra("Category","Hospital")
            startActivity(intent)
        }
        education.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d("Amount",amt.toString())
            val intent = Intent(this@Category_Selection,PaymentActivity::class.java)
            intent.putExtra("Amount",amt)
            intent.putExtra("Category","Education")
            startActivity(intent)
        }
        ecommerce.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d("Amount",amt.toString())
            val intent = Intent(this@Category_Selection,PaymentActivity::class.java)
            intent.putExtra("Amount",amt)
            intent.putExtra("Category","E-Commerce")
            startActivity(intent)
        }
        category4.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d("Amount",amt.toString())
            val intent = Intent(this@Category_Selection,PaymentActivity::class.java)
            intent.putExtra("Amount",amt)
            intent.putExtra("Category","Category 4")
            startActivity(intent)
        }
        other.setOnClickListener {
            val amt = intent.getStringExtra("Amount")
            Log.d("Amount",amt.toString())
            val intent = Intent(this@Category_Selection,PaymentActivity::class.java)
            intent.putExtra("Amount",amt)
            intent.putExtra("Category","Other")
            startActivity(intent)
        }
    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@Category_Selection, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}