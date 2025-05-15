package com.example.transact_ease.ui.activities

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Report.DateFilter
import com.example.transact_ease.data.model.Report.Filter
import com.example.transact_ease.data.model.Report.TransactionFilter
import com.example.transact_ease.data.model.Report.TransactionReportRequest
import com.example.transact_ease.data.model.Report.TransactionReportResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.ui.adapters.ReportTransactionAdapter
import com.example.transact_ease.utils.DateRangeManager
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class TransactionReportFragment : Fragment() {

    private val TAG = "Transactease"

    // Store the auth token at class level
    private var authToken: String = ""

    private val _searchQuery = MutableLiveData<String>()
    val searchQuery: LiveData<String> get() = _searchQuery

    private val _dateRange = MutableLiveData<Pair<String, String>>()
    val dateRange: LiveData<Pair<String, String>> get() = _dateRange

    private val _transactions = MutableLiveData<List<TransactionReportResponse.Transaction>?>()
    val transactions: LiveData<List<TransactionReportResponse.Transaction>?> get() = _transactions

    private val _summary = MutableLiveData<TransactionReportResponse.Summary?>()
    val summary: LiveData<TransactionReportResponse.Summary?> get() = _summary

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> get() = _isLoading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> get() = _error

    // Default values for required fields
    private val DEFAULT_MERCHANT_ID = "030524100000069"
    private val DEFAULT_TERMINAL_ID = "DT56789"

    // UI Components
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoData: TextView
    private lateinit var tvMerchantName: TextView
    private lateinit var tvMerchantId: TextView
    private lateinit var tvTerminalId: TextView
    private lateinit var tvLocation: TextView
    private lateinit var tvBatchNumber: TextView
    private lateinit var tvDate: TextView
    private lateinit var tvTotalTransactions: TextView
    private lateinit var tvTotalAmount: TextView
    private lateinit var tvPrintDate: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView: Initializing TransactionReportFragment view")
        val view = inflater.inflate(R.layout.fragment_transaction_report, container, false)

        // Initialize views
        Log.d(TAG, "Initializing UI components")
        recyclerView = view.findViewById(R.id.recyclerView)
        tvNoData = view.findViewById(R.id.tvNoData)
        tvMerchantName = view.findViewById(R.id.tvMerchantName)
        tvMerchantId = view.findViewById(R.id.tvMerchantId)
        tvTerminalId = view.findViewById(R.id.tvTerminalId)
        tvLocation = view.findViewById(R.id.tvLocation)
        tvBatchNumber = view.findViewById(R.id.tvBatchNumber)
        tvDate = view.findViewById(R.id.tvDate)
        tvTotalTransactions = view.findViewById(R.id.tvTotalTransactions)
        tvTotalAmount = view.findViewById(R.id.tvTotalAmount)
        tvPrintDate = view.findViewById(R.id.tvPrintDate)

        // Set up RecyclerView
        Log.d(TAG, "Setting up RecyclerView with LinearLayoutManager")
        recyclerView.layoutManager = LinearLayoutManager(context)

        // Set up observers
        setupObservers()

        // Ensure data is loaded when fragment is created
        loadTransactionsIfNeeded()

        Log.d(TAG, "View creation completed")
        return view
    }

    private fun setupObservers() {
        // Observe transactions
        transactions.observe(viewLifecycleOwner) { transactions ->
            // Handle null case safely
            if (transactions == null) {
                Log.d(TAG, "Transactions are null, showing no data view")
                tvNoData.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
                tvTotalTransactions.text = "Total Transactions: 0"
                tvTotalAmount.text = "Total Amount: ₹ 0.00"
                return@observe
            }

            Log.d(TAG, "Transactions observed: ${transactions.size} items")
            if (transactions.isEmpty()) {
                Log.d(TAG, "No transactions, showing no data view")
                tvNoData.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
                tvTotalTransactions.text = "Total Transactions: 0"
                tvTotalAmount.text = "Total Amount: ₹ 0.00"
            } else {
                Log.d(TAG, "Populating RecyclerView with transactions")
                tvNoData.visibility = View.GONE
                recyclerView.visibility = View.VISIBLE
                recyclerView.adapter = ReportTransactionAdapter(transactions)

                // Populate merchant info (using first transaction for simplicity)
                val transaction = transactions.first()
                Log.d(TAG, "Populating merchant info from transaction: ${transaction.transactionId}")
                tvMerchantName.text = "MERCHANT NAME: ${transaction.merchantName}"
                tvMerchantId.text = "MERCHANT ID: ${transaction.mid}"
                tvTerminalId.text = "TERMINAL ID: ${transaction.terminalid}"
                tvLocation.text = "LOCATION: ${transaction.location}"
                tvBatchNumber.text = "BATCH NUMBER: N/A" // Adjust if batch number is available
                tvDate.text = "DATE: ${dateRange.value?.first ?: ""} to ${dateRange.value?.second ?: ""}"

                // Update summary
                val totalAmount = transactions.sumOf { it.transactionAmount.toDouble() }
                Log.d(TAG, "Calculated total transactions: ${transactions.size}, total amount: $totalAmount")
                tvTotalTransactions.text = "Total Transactions: ${transactions.size}"
                tvTotalAmount.text = "Total Amount: ₹ ${String.format("%.2f", totalAmount)}"
                tvPrintDate.text = "Print Date: ${SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(System.currentTimeMillis())}"
            }
        }

        // Observe errors
        error.observe(viewLifecycleOwner) { error ->
            if (error != null) {
                Log.e(TAG, "Error observed: $error")
                tvNoData.text = error
                tvNoData.visibility = View.VISIBLE
                recyclerView.visibility = View.GONE
            }
        }

        // Observe search query and date range for additional filtering if needed
        searchQuery.observe(viewLifecycleOwner) { query ->
            Log.d(TAG, "Search query observed: $query")
        }

        dateRange.observe(viewLifecycleOwner) { dateRange ->
            if (dateRange != null) {
                val (fromDate, toDate) = dateRange
                Log.d(TAG, "Date range observed: from=$fromDate, to=$toDate")
                // Optional: Implement client-side filtering if needed
            }
        }
    }

    // Functions moved from ViewModel
    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setDateRange(fromDate: String, toDate: String) {
        _dateRange.value = Pair(fromDate, toDate)
    }

    private fun loadTransactionsIfNeeded() {
        Log.d(TAG, "Checking if transactions need to be loaded")

        // Only load if transactions are null or empty
        if (transactions.value.isNullOrEmpty()) {
            Log.d(TAG, "Transactions are null or empty, loading data")

            // Get token from SharedPreferences
            val sharedPreferences = requireContext().getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
            val token = sharedPreferences.getString("JWT_TOKEN", "") ?: ""

            // Store token at class level for reuse
            authToken = if (token.startsWith("Bearer ")) token else "Bearer $token"

            if (token.isNotEmpty()) {
                Log.d(TAG, "Token found, initiating API call to fetch transactions")
                // Get search query or use empty string
                val query = searchQuery.value ?: ""

                // Use DateRangeManager for date formats
                val fromDate = DateRangeManager.getApiFromDate()
                val toDate = DateRangeManager.getApiToDate()

                _dateRange.value = Pair(DateRangeManager.getDisplayFromDate(), DateRangeManager.getDisplayToDate())

                fetchTransactionReport(authToken, query, fromDate, toDate)
            } else {
                Log.e(TAG, "No token found in shared preferences, cannot load transactions")
            }
        } else {
            Log.d(TAG, "Transactions already loaded, count: ${transactions.value?.size}")
        }
    }

    fun fetchTransactionReport(
        token: String,
        transactionId: String,
        fromDate: String,
        toDate: String
    ) {
        _isLoading.value = true
        _error.value = null

        // Update the stored token
        authToken = token

        // Log the request parameters
        Log.d(TAG, "Fetching transaction report with:")
        Log.d(TAG, "Transaction ID: $transactionId")
        Log.d(TAG, "From Date: $fromDate")
        Log.d(TAG, "To Date: $toDate")

        // Validate token
        if (token.isBlank()) {
            _isLoading.value = false
            _error.value = "Authentication token is missing. Please login again."
            return
        }

        // Only enable date filter if transaction ID is NOT provided OR explicitly provided date range
        val useDateFilter = transactionId.isEmpty() || (fromDate.isNotEmpty() && toDate.isNotEmpty())

        // Create request based on what the user provided
        val request = TransactionReportRequest(
            transaction = TransactionFilter(
                transactionId = Filter(
                    // Only apply transaction ID filter if provided
                    filterApplied = transactionId.isNotEmpty(),
                    value = if (transactionId.isNotEmpty())
                        transactionId
                    else
                        ""
                ),
                transactionDate = DateFilter(
                    // Use date filter if we're not searching by ID OR dates were explicitly provided
                    filterApplied = useDateFilter,
                    fromValue = fromDate,
                    toValue = toDate
                ),
                merchantId = Filter(
                    filterApplied = false,
                    value = DEFAULT_MERCHANT_ID
                ),
                terminalId = Filter(
                    filterApplied = false,
                    value = DEFAULT_TERMINAL_ID
                )
            )
        )

        Log.d(TAG, "Report request: $request")

        // Log the request body for debugging
        try {
            val gson = Gson()
            val jsonRequest = gson.toJson(request)
            Log.d(TAG, "Request JSON: $jsonRequest")
        } catch (e: Exception) {
            Log.e(TAG, "Error serializing request to JSON", e)
        }

        // Make API call using Retrofit
        makeApiCall(token, request)
    }

    private fun makeApiCall(token: String, request: TransactionReportRequest) {
        _isLoading.value = true
        Log.d(TAG, "Making API call")

        try {
            // Important: Make sure token is properly formatted
            val authToken = if (token.startsWith("Bearer ")) token else "Bearer $token"

            // Update class-level token
            this.authToken = authToken

            val apiInterface = RetrofitClient.instance
            val call = apiInterface.transactionReport(authToken, request)

            call.enqueue(object : Callback<TransactionReportResponse> {
                override fun onResponse(
                    call: Call<TransactionReportResponse>,
                    response: Response<TransactionReportResponse>
                ) {
                    if (response.isSuccessful) {
                        val responseData = response.body()

                        // Log for debugging
                        Log.d(TAG, "API response body: ${Gson().toJson(responseData)}")
                        val transactions = responseData?.responseData?.transactions
                        Log.d(TAG, "API call successful, received ${transactions?.size ?: 0} transactions")

                        handleSuccessResponse(responseData)
                    } else {
                        // Log detailed error for debugging
                        try {
                            val errorBody = response.errorBody()?.string() ?: "No error body"
                            Log.e(TAG, "API error: code=${response.code()}, details: $errorBody")
                        } catch (e: Exception) {
                            Log.e(TAG, "Failed to read error body", e)
                        }

                        handleErrorResponse(response.code(), response.message())
                    }
                }

                override fun onFailure(call: Call<TransactionReportResponse>, t: Throwable) {
                    Log.e(TAG, "API call failed", t)
                    handleApiFailure(t)
                }
            })
        } catch (e: Exception) {
            Log.e(TAG, "Exception when making API call", e)
            _isLoading.value = false
            _error.value = "Network error: ${e.message}"
        }
    }

    private fun logTransactionDetails(response: TransactionReportResponse?) {
        if (response == null) {
            Log.w(TAG, "API response is null")
            return
        }

        // Log response code and description
        Log.d(TAG, "Response Code: ${response.responseCode}")
        Log.d(TAG, "Response Description: ${response.responseDesc}")
        Log.d(TAG, "Response Time: ${response.responseTime}")

        // Log summary information
        val summary = response.responseData.summery
        Log.d(TAG, "Summary - Total Transactions: ${summary.totalTransactions}")
        Log.d(TAG, "Summary - Total Amount: ${summary.totalAmount}")

        // Log transaction count and details
        val transactions = response.responseData.transactions
        if (transactions.isNullOrEmpty()) {
            Log.w(TAG, "No transactions found in API response")

            // Log query parameters for debugging
            Log.d(TAG, "API query parameters:")
            Log.d(TAG, " - Date range: ${_dateRange.value?.first} to ${_dateRange.value?.second}")
            Log.d(TAG, " - Search query: ${_searchQuery.value ?: "none"}")
        } else {
            Log.d(TAG, "Transaction details:")
            transactions.forEachIndexed { index, tx ->
                Log.d(TAG, "Transaction #${index+1}:")
                Log.d(TAG, " - ID: ${tx.transactionId}")
                Log.d(TAG, " - Date: ${tx.transactionDate}")
                Log.d(TAG, " - Amount: ${tx.transactionAmount}")
                Log.d(TAG, " - Status: ${tx.transactionStatus}")
            }
        }
    }

    private fun handleErrorResponse(code: Int, message: String) {
        _isLoading.value = false

        when (code) {
            401 -> {
                _error.value = "Session expired. Please login again."
            }
            404 -> {
                _error.value = "API endpoint not found. Please contact support."
            }
            500, 502, 503, 504 -> {
                _error.value = "Server error. Please try again later."
            }
            else -> {
                _error.value = "Error retrieving transaction data (Code: $code)"
            }
        }

        Log.e(TAG, "API error: $code $message")
    }

    private fun handleApiFailure(t: Throwable) {
        val errorMessage = t.message ?: "Unknown error"
        Log.e(TAG, "API failure: $errorMessage", t)

        _isLoading.value = false
        _error.value = "Failed to connect to the server. Please check your internet connection."
    }

    private fun handleSuccessResponse(response: TransactionReportResponse?) {
        _isLoading.value = false

        // Log detailed response information
        logTransactionDetails(response)

        if (response != null) {
            val transactions = response.responseData.transactions
            val summary = response.responseData.summery

            if (transactions.isNotEmpty()) {
                Log.d(TAG, "Received ${transactions.size} transactions")
                _transactions.value = transactions
                _summary.value = summary
                _error.value = null
            } else {
                Log.d(TAG, "API returned successfully but with no transaction data")
                _error.value = "No transactions found for the selected criteria."
            }
        } else {
            Log.d(TAG, "API response is null")
            _error.value = "No data received from server."
        }
    }

    fun applyDateFilter() {
        val searchQuery = _searchQuery.value ?: ""

        // Get token
        val sharedPreferences = requireContext().getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("JWT_TOKEN", "") ?: ""
        authToken = if (token.startsWith("Bearer ")) token else "Bearer $token"

        // Use DateRangeManager to get dates in correct format for API
        val fromDate = DateRangeManager.getApiFromDate()
        val toDate = DateRangeManager.getApiToDate()

        // For display format, we use a different format
        val displayFromDate = DateRangeManager.getDisplayFromDate()
        val displayToDate = DateRangeManager.getDisplayToDate()

        // Update the LiveData for UI updates
        _dateRange.value = Pair(displayFromDate, displayToDate)

        // Fetch the report with proper date formats
        if (token.isNotEmpty()) {
            Log.d(TAG, "Applying date filter with API formats - from: $fromDate, to: $toDate")
            Log.d(TAG, "Display formats - from: $displayFromDate, to: $displayToDate")
            fetchTransactionReport(authToken, searchQuery, fromDate, toDate)
        } else {
            Log.e(TAG, "No token found in shared preferences")
            _error.value = "Authentication token is missing. Please login again."
        }
    }
}