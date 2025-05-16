package com.example.transact_ease.ui.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Reports.Transaction
import java.text.SimpleDateFormat
import java.util.Locale

class TransactionReportAdapter : ListAdapter<Transaction, TransactionReportAdapter.TransactionViewHolder>(TransactionDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_report_transaction, parent, false)
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvTransactionId: TextView = itemView.findViewById(R.id.tvTransactionId)
        private val tvTransactionDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvTransactionAmount: TextView = itemView.findViewById(R.id.tvAmount)
        private val tvTransactionMode: TextView = itemView.findViewById(R.id.tvMode)
        private val tvTransactionStatus: TextView = itemView.findViewById(R.id.tvStatus)

        fun bind(transaction: Transaction) {
            tvTransactionId.text = transaction.transactionId

            // Format the date from API format to display format
            val apiFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
            val displayFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())

            try {
                val date = apiFormat.parse(transaction.transactionDate)
                tvTransactionDate.text = date?.let { displayFormat.format(it) } ?: transaction.transactionDate
            } catch (e: Exception) {
                tvTransactionDate.text = transaction.transactionDate
            }

            tvTransactionAmount.text = "₹ ${transaction.transactionAmount}"
            tvTransactionMode.text = transaction.transactionMode
            tvTransactionStatus.text = transaction.transactionStatus

            // Set different color for status based on its value
            when (transaction.transactionStatus.lowercase()) {
                "success", "approved" -> tvTransactionStatus.setTextColor(itemView.context.getColor(android.R.color.holo_green_dark))
                "failed", "declined" -> tvTransactionStatus.setTextColor(itemView.context.getColor(android.R.color.holo_red_dark))
                "pending" -> tvTransactionStatus.setTextColor(itemView.context.getColor(android.R.color.holo_orange_dark))
                else -> tvTransactionStatus.setTextColor(itemView.context.getColor(android.R.color.black))
            }
        }
    }

    class TransactionDiffCallback : DiffUtil.ItemCallback<Transaction>() {
        override fun areItemsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem.transactionId == newItem.transactionId
        }

        override fun areContentsTheSame(oldItem: Transaction, newItem: Transaction): Boolean {
            return oldItem == newItem
        }
    }
}