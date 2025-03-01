package com.example.transact_ease.ui.activity

import AmountRangeFilter
import DateRangeFilter
import FilterList
import FilterValue
import android.content.Intent
import android.os.Bundle
import android.view.View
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
import com.example.transact_ease.ui.adapter.TransactionHelper.searchTransaction

class PrintRecipt : AppCompatActivity() {

    private lateinit var transactionAdapter: TransactionAdapter
    private val transactionList = mutableListOf<Transaction>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_print_recipt)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

//        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
//        recyclerView.layoutManager = LinearLayoutManager(this)
//        val transactions = listOf(
//            Transaction("Payment #1233", "Card Payment", "Today, 2:30 PM", 50.50, R.drawable.correct),
//            Transaction("Payment #1234", "UPI Payment", "Yesterday, 1:00 PM", 120.00, R.drawable.correct)
//        )
//        transactionAdapter = TransactionAdapter(transactions) {transactionId ->
//            val intent = Intent(this, viewReceipt::class.java)
//            intent.putExtra("transactionId",transactionId)
//            startActivity(intent)
//        }
//        recyclerView.adapter = transactionAdapter

        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) {transactionId ->
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionId",transactionId)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        // Load all transactions by default
        searchTransaction(
            this,
            customerRefIdClass = FilterValue(filterApplied = false, value = ""),
            transactionIdClass = FilterValue(filterApplied = false, value = ""),
            transactionDateClass = DateRangeFilter(filterApplied = false, fromValue = "2025-01-22T23:36:30.162281", toValue = "2025-02-25T23:36:30.162281"),
            transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
            transactionStatusClass = FilterValue(filterApplied = false, value = ""),
            paymentModeClass = FilterList(filterApplied = false, values = listOf("IzzyPaySmartCard")),
            debitCreditClass = FilterValue(filterApplied = false, value = ""),
            transactionList = transactionList,  // Pass your list
            transactionAdapter = transactionAdapter // Pass your adapter
        )
    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@PrintRecipt, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}