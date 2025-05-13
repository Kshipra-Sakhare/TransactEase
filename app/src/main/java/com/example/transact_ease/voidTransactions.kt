package com.example.transact_ease

import FilterList
import FilterValue
import DateRangeFilter
import AmountRangeFilter
import TransactionFilter
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.data.model.TransactionSummary.Transaction
import com.example.transact_ease.ui.activities.DashboardActivity
import com.example.transact_ease.ui.activities.viewReceipt
import com.example.transact_ease.ui.activities.voidTransactionProcessing
import com.example.transact_ease.ui.adapters.TransactionAdapter
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.TransactionHelper.searchTransaction
import com.google.android.material.card.MaterialCardView
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class voidTransactions : AppCompatActivity() {

    private val TAG = "TransactEase"
    private val transactionList = mutableListOf<Transaction>()
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var fromDateTime: String
    private lateinit var toDateTime: String
    private lateinit var searchView: androidx.appcompat.widget.SearchView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_void_transactions)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set up date range for current day
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        fromDateTime = LocalDateTime.now().with(LocalTime.MIDNIGHT).format(formatter)
        toDateTime = LocalDateTime.now().format(formatter)

        // Initialize RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) { transactionId, transactionDateTime ->
            val intent = Intent(this, voidTransactionProcessing::class.java)
            intent.putExtra("transactionId", transactionId)
            intent.putExtra("transactionDateTime", transactionDateTime)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        // Set up search functionality
        setupSearchBar()
    }

    private fun setupSearchBar() {
        val searchBarCard = findViewById<MaterialCardView>(R.id.searchBarCard)
        searchView = findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView)

        searchView.isIconified = false
        searchView.clearFocus()

        searchBarCard.setOnClickListener {
            searchView.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(searchView, InputMethodManager.SHOW_IMPLICIT)
        }

        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                // Hide keyboard on submit
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(searchView.windowToken, 0)
                performSearch(query)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // We will not perform search on text change anymore
                // This allows users to type without triggering search on every keystroke
                return true
            }
        })

        val closeButton = searchView.findViewById<ImageView>(androidx.appcompat.R.id.search_close_btn)
        closeButton?.setOnClickListener {
            searchView.setQuery("", false)
            searchView.clearFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(searchView.windowToken, 0)

            // Clear search results
            transactionList.clear()
            transactionAdapter.notifyDataSetChanged()
        }
    }

    // Function to handle search button click
    fun onSearchButtonClicked(view: View) {
        val query = searchView.query.toString()
        performSearch(query)

        // Hide keyboard
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchView.windowToken, 0)
        searchView.clearFocus()
    }

    // Extracted search logic to be reused by both search methods
    private fun performSearch(query: String?) {
        val txn_id = query?.trim()?:""

        Log.d(TAG, "Searching for transaction ID: $txn_id")

        // Filter for void transactions with the searched transaction ID
        val transactionFilter = TransactionFilter(
            customerRefId = FilterValue(false, ""),
            transactionId = FilterValue(true, txn_id),
            transactionDate = DateRangeFilter(
                filterApplied = true,
                fromValue = fromDateTime,
                toValue = toDateTime
            ),
            transactionAmount = AmountRangeFilter(
                filterApplied = false,
                minValue = 0,
                maxValue = Int.MAX_VALUE
            ),
            transactionStatus = FilterValue(
                filterApplied = false,
                value = ""
            ),
            paymentMode = FilterList(
                filterApplied = false,
                values = listOf()
            ),
            debitCredit = FilterValue(
                filterApplied = false,
                value = ""
            )
        )

        searchTransaction(
            context = this@voidTransactions,
            customerRefIdClass = FilterValue(false, ""),
            transactionIdClass = transactionFilter.transactionId,
            transactionDateClass = transactionFilter.transactionDate,
            transactionAmountClass = transactionFilter.transactionAmount,
            transactionStatusClass = transactionFilter.transactionStatus,
            paymentModeClass = transactionFilter.paymentMode,
            debitCreditClass = transactionFilter.debitCredit,
            transactionList = transactionList,
            transactionAdapter = transactionAdapter
        )
    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@voidTransactions, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}