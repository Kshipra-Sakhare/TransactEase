package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Transaction
import com.example.transact_ease.ui.adapter.TransactionAdapter

class PrintRecipt : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_print_recipt)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // 1. Find the RecyclerView in the layout
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        // 2. Set the LayoutManager
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 3. Prepare the list of transactions
        val transactions = listOf(
            Transaction("Payment #1233", "Card Payment", "Today, 2:30 PM", 50.50, R.drawable.correct),
            Transaction("Payment #1234", "UPI Payment", "Yesterday, 1:00 PM", 120.00, R.drawable.correct)
        )

        // 4. Attach the adapter to the RecyclerView
        recyclerView.adapter = TransactionAdapter(transactions) { transaction ->
            // Navigate to the viewReceipt activity
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionNumber", transaction.number)
            intent.putExtra("transactionType", transaction.type)
            intent.putExtra("transactionTime", transaction.time)
            intent.putExtra("transactionAmount", transaction.amount)
//            intent.putExtra("uid", transaction.uid)
//            intent.putExtra("tid", transaction.tid)
//            intent.putExtra("mid", transaction.mid)
            startActivity(intent)
        }

        val backarr=findViewById<ImageView>(R.id.backarrow)
        backarr.setOnClickListener {
            startActivity(Intent(this@PrintRecipt,DashboardActivity::class.java))
            finish()
        }
    }
}