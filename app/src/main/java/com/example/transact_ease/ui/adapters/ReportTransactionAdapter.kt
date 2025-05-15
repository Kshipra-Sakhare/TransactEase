package com.example.transact_ease.ui.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Report.TransactionReportResponse

class ReportTransactionAdapter(private val transactions: List<TransactionReportResponse.Transaction>) :
    RecyclerView.Adapter<ReportTransactionAdapter.ViewHolder>() {

    private val TAG = "ReportTransactionAdapter"

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvTransactionId: TextView = view.findViewById(R.id.tvTransactionId)
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvMode: TextView = view.findViewById(R.id.tvMode)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        Log.d(TAG, "Creating ViewHolder for transaction item")
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report_transaction, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val transaction = transactions[position]
        Log.d(TAG, "Binding transaction at position $position: ${transaction.transactionId}")
        holder.tvTransactionId.text = transaction.transactionId
        holder.tvDate.text = transaction.transactionDate
        holder.tvAmount.text = "₹ ${transaction.transactionAmount}"
        holder.tvMode.text = transaction.transactionMode
        holder.tvStatus.text = transaction.transactionStatus
    }

    override fun getItemCount(): Int {
        Log.d(TAG, "Returning item count: ${transactions.size}")
        return transactions.size
    }
}