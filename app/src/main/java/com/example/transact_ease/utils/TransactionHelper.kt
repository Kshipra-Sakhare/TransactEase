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
        val sharedPreferences = context.getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("JWT_TOKEN", null)
        if (token.isNullOrEmpty()) {
            Toast.makeText(context, "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val request = TransactionRequest(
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

        val call = RetrofitClient.instance.getTransactionHistory("Bearer $token", request)
        call.enqueue(object : Callback<TransactionResponse> {
            override fun onResponse(
                call: Call<TransactionResponse>,
                response: Response<TransactionResponse>
            ) {
                var debitorcredit = "Credit"
                if (debitCreditClass.filterApplied) {
                    debitorcredit = debitCreditClass.value
                }
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.responseCode == "0") {
                            val transactions = it.responseData
                                .filter { transaction -> transaction.debitCredit == debitorcredit }
                                .map { transaction ->
                                    Transaction(
                                        number = transaction.transactionId,
                                        type = transaction.transactionMode ?: "Unknown",
                                        time = transaction.transactionDate ?: "N/A",
                                        amount = transaction.transactionAmount ?: 0.0,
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
                                //Toast.makeText(context, "LOADED", Toast.LENGTH_SHORT).show()
                                transactionList.clear()
                                transactionList.addAll(transactions)
                                transactionAdapter.notifyDataSetChanged()
                            }
                        } else {
                            Toast.makeText(
                                context,
                                "Error: ${it.responseDesc}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } else {
                    Toast.makeText(
                        context,
                        "API Error: ${response.message()}",
                        Toast.LENGTH_LONG
                    ).show()
                    Log.d("TRANSACTEASE","API Error: ${response}")
                }
            }

            override fun onFailure(call: Call<TransactionResponse>, t: Throwable) {
                Toast.makeText(context, "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
