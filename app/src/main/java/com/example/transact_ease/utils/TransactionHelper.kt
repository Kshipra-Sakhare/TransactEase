package com.example.transact_ease.utils

import AmountRangeFilter
import DateRangeFilter
import FilterList
import FilterValue
import TransactionFilter
import TransactionRequest
import android.content.Context
import android.util.Log
import android.widget.Toast
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Search_Transaction.TransactionResponse
import com.example.transact_ease.data.model.TransactionSummary.Transaction
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.ui.adapters.TransactionAdapter
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

object TransactionHelper {
    private const val TAG = "TransactEase"

    // Store the current request for potential retries
    private var currentCustomerRefIdClass: FilterValue<String>? = null
    private var currentTransactionIdClass: FilterValue<String>? = null
    private var currentTransactionDateClass: DateRangeFilter? = null
    private var currentTransactionAmountClass: AmountRangeFilter? = null
    private var currentTransactionStatusClass: FilterValue<String>? = null
    private var currentPaymentModeClass: FilterList<String>? = null
    private var currentDebitCreditClass: FilterValue<String>? = null

    fun searchTransaction(
        context: Context,
        customerRefIdClass: FilterValue<String>,
        transactionIdClass: FilterValue<String>,
        transactionDateClass: DateRangeFilter,
        transactionAmountClass: AmountRangeFilter,
        transactionStatusClass: FilterValue<String>,
        paymentModeClass: FilterList<String>,
        debitCreditClass: FilterValue<String>,
        transactionList: MutableList<Transaction>,
        transactionAdapter: TransactionAdapter
    ) {
        // Store current request parameters for potential retries
        currentCustomerRefIdClass = customerRefIdClass
        currentTransactionIdClass = transactionIdClass
        currentTransactionDateClass = transactionDateClass
        currentTransactionAmountClass = transactionAmountClass
        currentTransactionStatusClass = transactionStatusClass
        currentPaymentModeClass = paymentModeClass
        currentDebitCreditClass = debitCreditClass

        val token = getAuthToken(context)
        if (token.isNullOrEmpty()) {
            Toast.makeText(context, "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val request = createTransactionRequest(
            customerRefIdClass,
            transactionIdClass,
            transactionDateClass,
            transactionAmountClass,
            transactionStatusClass,
            paymentModeClass,
            debitCreditClass
        )

        fetchTransactionHistory(context, request, token, transactionList, transactionAdapter)
    }

    private fun createTransactionRequest(
        customerRefIdClass: FilterValue<String>,
        transactionIdClass: FilterValue<String>,
        transactionDateClass: DateRangeFilter,
        transactionAmountClass: AmountRangeFilter,
        transactionStatusClass: FilterValue<String>,
        paymentModeClass: FilterList<String>,
        debitCreditClass: FilterValue<String>
    ): TransactionRequest {
        return TransactionRequest(
            transaction = TransactionFilter(
                customerRefId = customerRefIdClass,
                transactionId = transactionIdClass,
                transactionDate = transactionDateClass,
                transactionAmount = transactionAmountClass,
                transactionStatus = transactionStatusClass,
                paymentMode = paymentModeClass,
                debitCredit = debitCreditClass
            )
        )
    }

    private fun fetchTransactionHistory(
        context: Context,
        request: TransactionRequest,
        token: String,
        transactionList: MutableList<Transaction>,
        transactionAdapter: TransactionAdapter
    ) {
        val call = RetrofitClient.instance.getTransactionHistory("Bearer $token", request)
        call.enqueue(object : Callback<TransactionResponse> {
            override fun onResponse(
                call: Call<TransactionResponse>,
                response: Response<TransactionResponse>
            ) {
                Log.d(TAG, "Transaction History API response: ${response.body()}")
                if (response.isSuccessful) {
                    response.body()?.let {
                        handleSuccessfulResponse(context, it, transactionList, transactionAdapter)
                    }
                } else {
                    handleErrorResponse(context, response, transactionList, transactionAdapter)
                }
            }

            override fun onFailure(call: Call<TransactionResponse>, t: Throwable) {
                Log.e(TAG, "Network Error: ${t.message}", t)
                Toast.makeText(context, "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

    private fun handleSuccessfulResponse(
        context: Context,
        transactionResponse: TransactionResponse,
        transactionList: MutableList<Transaction>,
        transactionAdapter: TransactionAdapter
    ) {
        var debitorcredit = "Credit"
        if (currentDebitCreditClass?.filterApplied == true) {
            debitorcredit = currentDebitCreditClass?.value ?: "Credit"
        }

        if (transactionResponse.responseCode == "0") {
            val transactions = transactionResponse.responseData
                .filter { transaction -> transaction.debitCredit == debitorcredit }
                .map { transaction ->
                    Transaction(
                        number = transaction.transactionId,
                        type = transaction.transactionMode,
                        time = transaction.transactionDate,
                        amount = transaction.transactionAmount,
                        checkIcon = R.drawable.correct
                    )
                }

            if (transactions.isEmpty()) {
                Toast.makeText(
                    context,
                    "No transactions found for such filters.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                transactionList.clear()
                transactionList.addAll(transactions)
                transactionAdapter.notifyDataSetChanged()
            }
        } else {
            Toast.makeText(
                context,
                "Error: ${transactionResponse.responseDesc}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun handleErrorResponse(
        context: Context,
        response: Response<TransactionResponse>,
        transactionList: MutableList<Transaction>,
        transactionAdapter: TransactionAdapter
    ) {
        val errorBody = response.errorBody()?.string()
        Log.e(TAG, "Transaction API error: $errorBody")

        // Handle 401 error (token expired)
        if (response.code() == 401) {
            Log.d("TokenAuthenticator", "Auth token expired. Token refresh should be handled by TokenAuthenticator.")
            Toast.makeText(
                context,
                "Session expired. Refreshing...",
                Toast.LENGTH_SHORT
            ).show()

            // Get the fresh token after a short delay to allow TokenAuthenticator to complete
            android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                val freshToken = getAuthToken(context)
                if (freshToken != null && canRetryRequest()) {
                    Log.d(TAG, "Retrying with fresh token")
                    // Recreate the request with stored parameters
                    val request = createTransactionRequest(
                        currentCustomerRefIdClass!!,
                        currentTransactionIdClass!!,
                        currentTransactionDateClass!!,
                        currentTransactionAmountClass!!,
                        currentTransactionStatusClass!!,
                        currentPaymentModeClass!!,
                        currentDebitCreditClass!!
                    )
                    // Retry with fresh token
                    fetchTransactionHistory(context, request, freshToken, transactionList, transactionAdapter)
                } else {
                    Log.e(TAG, "Could not refresh token or retry parameters missing")
                    Toast.makeText(
                        context,
                        "Session expired. Please log in again.",
                        Toast.LENGTH_SHORT
                    ).show()
                    // Could navigate to login here if needed
                }
            }, 1000) // 1 second delay to allow token refresh to complete
        } else {
            Toast.makeText(
                context,
                "API Error: ${response.code()} - ${response.message()}",
                Toast.LENGTH_LONG
            ).show()
            Log.e(TAG, "API Error: ${response.code()} - ${response.message()}")
        }
    }

    private fun getAuthToken(context: Context): String? {
        val sharedPreferences = context.getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        return sharedPreferences.getString("JWT_TOKEN", null)
    }

    private fun canRetryRequest(): Boolean {
        // Check if all necessary parameters for retry are available
        return currentCustomerRefIdClass != null &&
                currentTransactionIdClass != null &&
                currentTransactionDateClass != null &&
                currentTransactionAmountClass != null &&
                currentTransactionStatusClass != null &&
                currentPaymentModeClass != null &&
                currentDebitCreditClass != null
    }
}