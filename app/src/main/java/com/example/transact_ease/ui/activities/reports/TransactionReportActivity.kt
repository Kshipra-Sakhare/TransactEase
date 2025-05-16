package com.example.transact_ease.ui.activities.reports

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.SharedPreferences
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Reports.DateRangeFilter
import com.example.transact_ease.data.model.Reports.FilterValue
import com.example.transact_ease.data.model.Reports.Transaction
import com.example.transact_ease.data.model.Reports.TransactionFilter
import com.example.transact_ease.data.model.Reports.TransactionReportRequest
import com.example.transact_ease.data.model.Reports.TransactionReportResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.ui.adapters.TransactionReportAdapter
import com.example.transact_ease.utils.AppConfig
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class TransactionReportActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private var fromDate: Calendar = Calendar.getInstance()
    private var toDate: Calendar = Calendar.getInstance()
    private var isFromDateSelected = false
    private var isToDateSelected = false
    private lateinit var transactionReportAdapter: TransactionReportAdapter
    private val TAG = "TRANSACTEASE"

    // UI Elements
    private lateinit var fromDateButton: MaterialButton
    private lateinit var toDateButton: MaterialButton
    private lateinit var applyFiltersButton: MaterialButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoData: TextView
    private lateinit var tvMerchantNameValue: TextView
    private lateinit var tvMerchantIdValue: TextView
    private lateinit var tvTerminalIdValue: TextView
    private lateinit var tvLocationValue: TextView
    private lateinit var tvBatchNumberValue: TextView
    private lateinit var tvDateValue: TextView
    private lateinit var tvPrintDateValue: TextView
    private lateinit var tvGeneratedByValue: TextView
    private lateinit var tvTotalTransactionsValue: TextView
    private lateinit var tvTotalAmountValue: TextView
    private lateinit var backButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transaction_report)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        prefs = getSharedPreferences("APOS_PREFS", MODE_PRIVATE)

        initViews()
        setupRecyclerView()
        setupDateButtons()
        setupApplyFiltersButton()

        // Set current date as print date
        tvPrintDateValue.text = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(Date())

        // Set merchant info from preferences if available
        tvMerchantNameValue.text = "Sai Petroleum"
        tvMerchantIdValue.text = AppConfig.MID
        tvTerminalIdValue.text = AppConfig.TID
        tvLocationValue.text = "Pune"
        //tvBatchNumberValue.text = prefs.getString("BATCH_NUMBER", "--")
        tvDateValue.text = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        tvGeneratedByValue.text = "POS Operator"
    }

    private fun initViews() {
        fromDateButton = findViewById(R.id.fromDateButton)
        toDateButton = findViewById(R.id.toDateButton)
        applyFiltersButton = findViewById(R.id.applyFiltersButton)
        recyclerView = findViewById(R.id.recyclerView)
        tvNoData = findViewById(R.id.tvNoData)
        tvMerchantNameValue = findViewById(R.id.tvMerchantNameValue)
        tvMerchantIdValue = findViewById(R.id.tvMerchantIdValue)
        tvTerminalIdValue = findViewById(R.id.tvTerminalIdValue)
        tvLocationValue = findViewById(R.id.tvLocationValue)
        tvBatchNumberValue = findViewById(R.id.tvBatchNumberValue)
        tvDateValue = findViewById(R.id.tvDateValue)
        tvPrintDateValue = findViewById(R.id.tvPrintDateValue)
        tvGeneratedByValue = findViewById(R.id.tvGeneratedByValue)
        tvTotalTransactionsValue = findViewById(R.id.tvTotalTransactionsValue)
        tvTotalAmountValue = findViewById(R.id.tvTotalAmountValue)
        backButton = findViewById(R.id.backButton)
    }

    private fun setupRecyclerView() {
        transactionReportAdapter = TransactionReportAdapter()
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@TransactionReportActivity)
            adapter = transactionReportAdapter
        }
    }

    private fun setupDateButtons() {
        fromDateButton.setOnClickListener {
            showDateTimePicker(true)
        }

        toDateButton.setOnClickListener {
            showDateTimePicker(false)
        }
    }

    private fun setupApplyFiltersButton() {
        applyFiltersButton.setOnClickListener {
            if (!isFromDateSelected || !isToDateSelected) {
                Toast.makeText(this, "Please select both From Date and To Date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            fetchTransactionReport()
        }
    }

    private fun showDateTimePicker(isFromDate: Boolean) {
        val calendar = if (isFromDate) fromDate else toDate

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)

                        if (isFromDate) {
                            isFromDateSelected = true
                            updateDateButtonText(fromDateButton, calendar.time)
                            fromDate = calendar
                        } else {
                            isToDateSelected = true
                            updateDateButtonText(toDateButton, calendar.time)
                            toDate = calendar
                        }
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateButtonText(button: MaterialButton, date: Date) {
        val displayFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        button.text = displayFormat.format(date)
    }

    private fun getFormattedTimestamp(calendar: Calendar): String {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(calendar.time)
    }

    private fun fetchTransactionReport() {
        applyFiltersButton.isEnabled = false

        val fromDateStr = getFormattedTimestamp(fromDate)
        val toDateStr = getFormattedTimestamp(toDate)

        val request = TransactionReportRequest(
            transaction = TransactionFilter(
                transactionId = FilterValue(filterApplied = false, value = ""),
                terminalId = FilterValue(filterApplied = true, value = AppConfig.TID),
                merchantId = FilterValue(filterApplied = true, value = AppConfig.MID),
                transactionDate = DateRangeFilter(
                    filterApplied = true,
                    fromValue = fromDateStr,
                    toValue = toDateStr
                )
            )
        )

        val token = "Bearer ${prefs.getString("AUTH_TOKEN", "")}"

        RetrofitClient.instance.getTransactionReport(token, request)
            .enqueue(object : Callback<TransactionReportResponse> {
                override fun onResponse(
                    call: Call<TransactionReportResponse>,
                    response: Response<TransactionReportResponse>
                ) {
                    applyFiltersButton.isEnabled = true

                    if (response.isSuccessful) {
                        val data = response.body()?.responseData
                        if (data != null) {
                            updateReportData(data.summery.totalTransactions,
                                data.summery.totalAmount,
                                data.transactions)
                        } else {
                            Log.d(TAG,"No data received from server")
                        }
                    } else {
                        Log.d(TAG,"Error: ${response.code()} - ${response.message()}")
                    }
                }

                override fun onFailure(call: Call<TransactionReportResponse>, t: Throwable) {
                    applyFiltersButton.isEnabled = true
                    Log.d(TAG,"Network error: ${t.message}")
                }
            })
    }

    private fun updateReportData(totalTransactions: Int, totalAmount: String, transactions: List<Transaction>) {
        // Update summary information
        tvTotalTransactionsValue.text = totalTransactions.toString()
        tvTotalAmountValue.text = totalAmount

        // Update transaction list
        if (transactions.isEmpty()) {
            tvNoData.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvNoData.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            transactionReportAdapter.submitList(transactions)

            // Set additional merchant info from the first transaction if available
            if (transactions.isNotEmpty()) {
                val firstTransaction = transactions[0]
                tvMerchantNameValue.text = firstTransaction.merchantName
                tvMerchantIdValue.text = firstTransaction.mid
                tvTerminalIdValue.text = firstTransaction.terminalid
                tvLocationValue.text = firstTransaction.location
            }
        }
    }

    fun onBackButtonClicked(view: View) {
        startActivity(
            Intent(
                this@TransactionReportActivity,
                ReportActivity::class.java
            )
        )
        finish()
    }
}