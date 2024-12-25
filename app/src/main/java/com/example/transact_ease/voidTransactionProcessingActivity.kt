package com.example.transact_ease

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class voidTransactionProcessingActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_void_transaction_processing)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun onVoidTransactionButtonClicked(view: View) {
        Toast.makeText(this@voidTransactionProcessingActivity,"Transaction voided Successfully."
            ,Toast.LENGTH_SHORT).show()
    }

    fun onBackButtonPressed(view: View) {
        startActivity(Intent(this@voidTransactionProcessingActivity,voidTransactions::class.java))
    }
}