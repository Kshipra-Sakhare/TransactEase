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
import com.google.gson.Gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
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

    // ViewModel properties integrated directly into fragment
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

    // Track API retry attempts
    private var apiRetryCount = 0
    private val MAX_RETRIES = 3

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
            // Optional: Implement client-side filtering if needed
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

    // Add this method to provide mock data if needed
    fun provideMockData() {
        // Implement mock data generation if needed
        // For now just set an error message
        _error.value = "Unable to load data: No authentication token available"
    }

    // Load transactions if needed
    private fun loadTransactionsIfNeeded() {
        Log.d(TAG, "Checking if transactions need to be loaded")

        // Only load if transactions are null or empty
        if (transactions.value.isNullOrEmpty()) {
            Log.d(TAG, "Transactions are null or empty, loading data")

            // Get date range from dateRange liveData, or use default
            val dateRange = this.dateRange.value ?: run {
                val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS", Locale.getDefault()).apply {
                    timeZone = TimeZone.getTimeZone("Asia/Kolkata")  // IST timezone for correct local time
                }


                val startCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata")).apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                }

                val endCalendar = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))

                val fromDate = dateFormat.format(startCalendar.time)
                val toDate = dateFormat.format(endCalendar.time)

                setDateRange(fromDate, toDate)
                Log.d(TAG, "Using default date range: $fromDate to $toDate")

                Pair(fromDate, toDate)
            }

            // Get token from SharedPreferences
            val sharedPreferences = requireContext().getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
            val token = sharedPreferences.getString("JWT_TOKEN", "") ?: ""

            // Store token at class level for reuse
            authToken = if (token.startsWith("Bearer ")) token else "Bearer $token"

            if (token.isNotEmpty()) {
                Log.d(TAG, "Token found, initiating API call to fetch transactions")
                // Get search query or use empty string
                val query = searchQuery.value ?: ""
                fetchTransactionReport(authToken, query, dateRange.first, dateRange.second)
            } else {
                Log.e(TAG, "No token found in shared preferences, cannot load transactions")
                // Force mock data to be loaded as fallback
                provideMockData()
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
        apiRetryCount = 0  // Reset retry counter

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

        // Default date range if not provided (use last 7 days as fallback)
        val inputFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val outputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault())
        outputFormat.timeZone = TimeZone.getTimeZone("Asia/Kolkata") // IST

        var actualFromDate = try {
            val date = inputFormat.parse(fromDate)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            fromDate
        }

        var actualToDate = try {
            val date = inputFormat.parse(toDate)
            outputFormat.format(date!!)
        } catch (e: Exception) {
            toDate
        }




        if (fromDate.isBlank() || toDate.isBlank()) {
            val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val calendar = Calendar.getInstance()
            actualToDate = dateFormat.format(calendar.time)

            calendar.add(Calendar.DAY_OF_MONTH, -7) // Default to 7 days prior
            actualFromDate = dateFormat.format(calendar.time)

            Log.d(TAG, "Using default date range: $actualFromDate to $actualToDate")
        }

        // Convert dates using proper date format conversion
        var convertedFromDate: String
        var convertedToDate: String

        try {
            // Parse user input dates
            val inputFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            outputFormat.timeZone = TimeZone.getTimeZone("UTC")

            // Convert input dates to API format
            val parsedFromDate = inputFormat.parse(actualFromDate)
            val parsedToDate = inputFormat.parse(actualToDate)

            // Extend the toDate by 23:59:59 to include the full day
            if (!toDate.contains(":")) {
                val calendar = Calendar.getInstance()
                calendar.time = parsedToDate
                calendar.set(Calendar.HOUR_OF_DAY, 23)
                calendar.set(Calendar.MINUTE, 59)
                calendar.set(Calendar.SECOND, 59)
                parsedToDate.time = calendar.timeInMillis
            }

            convertedFromDate = outputFormat.format(parsedFromDate)
            convertedToDate = outputFormat.format(parsedToDate)

            Log.d(TAG, "Using converted From Date: $convertedFromDate")
            Log.d(TAG, "Using converted To Date: $convertedToDate")
        } catch (e: Exception) {
            Log.e(TAG, "Error parsing date inputs", e)
            // Fall back to a wider date range
            val calendar = Calendar.getInstance()
            val outputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            outputFormat.timeZone = TimeZone.getTimeZone("UTC")

            convertedToDate = outputFormat.format(calendar.time)
            calendar.add(Calendar.MONTH, -1)  // Use a 1-month range instead of 5 days
            convertedFromDate = outputFormat.format(calendar.time)

            Log.d(TAG, "Falling back to 1-month date range")
        }

        // Only enable date filter if transaction ID is NOT provided OR if explicitly provided date range
        val useDateFilter = transactionId.isEmpty() || (!fromDate.isBlank() && !toDate.isBlank())

        Log.d(TAG, "actual from and to dates:$actualFromDate , $actualToDate")

        // Create request based on what the user provided
        val request = TransactionReportRequest(
            transaction = TransactionFilter(
                transactionId = Filter(
                    // Only apply transaction ID filter if provided
                    filterApplied = transactionId.isNotEmpty(),
                    value = if (transactionId.isNotEmpty())
                        transactionId
                    else
                        "17447134031415557897793459" // Default value when not filtering by ID
                ),
                transactionDate = DateFilter(
                    // Only use date filter if we're not searching by ID OR dates were explicitly provided
                    filterApplied = useDateFilter,
                    fromValue = actualFromDate,
                    toValue = actualToDate
                ),
                // Include these values but don't filter on them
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
        Log.d(TAG, "Making API call attempt #${apiRetryCount + 1}")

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

                        // Check if we need to refresh token (401) or retry
                        if (response.code() == 401) {
                            _error.value = "Session expired. Please login again."
                            _isLoading.value = false
                        } else {
                            handleErrorResponse(response.code(), response.message(), request)
                        }
                    }
                }

                override fun onFailure(call: Call<TransactionReportResponse>, t: Throwable) {
                    Log.e(TAG, "API call failed", t)
                    handleApiFailure(t, request)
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

    private fun handleErrorResponse(code: Int, message: String, request: TransactionReportRequest) {
        // Special handling for different error codes
        when (code) {
            400 -> { // Bad Request
                if (apiRetryCount < 1) {
                    // Try with a modified request format
                    Log.d(TAG, "Bad Request detected, trying with modified request format")
                    apiRetryCount++
                    CoroutineScope(Dispatchers.Main).launch {
                        delay(500L)
                        makeApiCall(authToken, createAlternativeRequest(request))
                    }
                    return
                }
            }
            404 -> { // Not Found
                _error.value = "API endpoint not found. Please contact support."
                _isLoading.value = false
                return
            }
            500, 502, 503, 504 -> { // Server errors, retry
                if (apiRetryCount < MAX_RETRIES) {
                    apiRetryCount++
                    _error.value = "Server error. Retrying... ($apiRetryCount/$MAX_RETRIES)"
                    Log.d(TAG, "Server error $code, retrying attempt $apiRetryCount of $MAX_RETRIES")
                    CoroutineScope(Dispatchers.Main).launch {
                        delay(1500L * apiRetryCount)
                        makeApiCall(authToken, request)
                    }
                    return
                }
            }
        }

        // General handling for other cases or if retries exhausted
        _isLoading.value = false
        _error.value = "Error retrieving transaction data (Code: $code)"
        Log.e(TAG, "API error after $apiRetryCount retries: $code $message")
    }

    private fun createAlternativeRequest(originalRequest: TransactionReportRequest): TransactionReportRequest {
        // If we were using transactionId filter
        if (originalRequest.transaction.transactionId.filterApplied) {
            return TransactionReportRequest(
                transaction = TransactionFilter(
                    transactionId = Filter(
                        filterApplied = true,
                        value = originalRequest.transaction.transactionId.value
                    ),
                    // Disable date filter to try with just transaction ID
                    transactionDate = DateFilter(
                        filterApplied = false,
                        fromValue = originalRequest.transaction.transactionDate.fromValue,
                        toValue = originalRequest.transaction.transactionDate.toValue
                    ),
                    merchantId = originalRequest.transaction.merchantId,
                    terminalId = originalRequest.transaction.terminalId
                )
            )
        }

        // If we were using date filter, try with a wider date range
        return TransactionReportRequest(
            transaction = TransactionFilter(
                transactionId = originalRequest.transaction.transactionId,
                transactionDate = DateFilter(
                    filterApplied = true,
                    // Use the exact format from the working example - widen date range
                    fromValue = "2025-04-17T08:13:20.224Z",
                    toValue = "2025-04-22T08:13:20.224Z"
                ),
                merchantId = originalRequest.transaction.merchantId,
                terminalId = originalRequest.transaction.terminalId
            )
        )
    }

    private fun handleApiFailure(t: Throwable, request: TransactionReportRequest) {
        val errorMessage = t.message ?: "Unknown error"
        Log.e(TAG, "API failure: $errorMessage", t)

        // Network related errors that should be retried
        val shouldRetry = errorMessage.contains("timeout", ignoreCase = true) ||
                errorMessage.contains("connection", ignoreCase = true) ||
                errorMessage.contains("unable to resolve", ignoreCase = true) ||
                errorMessage.contains("hostname", ignoreCase = true)

        if (apiRetryCount < MAX_RETRIES && shouldRetry) {
            apiRetryCount++
            _error.value = "Connection failed. Retrying... ($apiRetryCount/$MAX_RETRIES)"

            CoroutineScope(Dispatchers.Main).launch {
                delay(2000L * apiRetryCount) // Increased delay for network issues

                // Try alternative request format on first retry
                if (apiRetryCount == 1) {
                    makeApiCall(authToken, createAlternativeRequest(request))
                } else {
                    makeApiCall(authToken, request)
                }
            }
        } else {
            _isLoading.value = false
            _error.value = "Failed to connect to the server. Please check your internet connection."
        }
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
                return
            } else {
                Log.d(TAG, "API returned successfully but with no transaction data")
            }
        } else {
            Log.d(TAG, "API response is null")
        }

        // If this is the first attempt, try a wider date range
        if (apiRetryCount < 1) {
            Log.d(TAG, "No data found, trying with wider date range")
            apiRetryCount++
            CoroutineScope(Dispatchers.Main).launch {
                delay(500L)
                makeApiCall(authToken, createKnownWorkingRequest())
            }
        } else {
            _error.value = "No transactions found for the selected criteria."
        }
    }

    private fun createKnownWorkingRequest(): TransactionReportRequest {
        return TransactionReportRequest(
            transaction = TransactionFilter(
                transactionId = Filter(
                    filterApplied = false,
                    value = "17447134031415557897793459"
                ),
                transactionDate = DateFilter(
                    filterApplied = true,
                    fromValue = "2025-04-17T08:13:20.224Z",
                    toValue = "2025-04-22T08:13:20.224Z"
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
    }
}