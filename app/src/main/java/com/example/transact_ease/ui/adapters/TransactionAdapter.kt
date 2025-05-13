package com.example.transact_ease.ui.adapters

import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.TransactionSummary.Transaction

class TransactionAdapter(
    private val transactions: List<Transaction>,
    private val onItemClicked: (String, String) -> Unit // Accepts transaction ID and transaction Datetime
) : RecyclerView.Adapter<TransactionAdapter.TransactionViewHolder>() {

    inner class TransactionViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val paymentNumber: TextView = itemView.findViewById(R.id.tvPaymentNumber)
        val paymentType: TextView = itemView.findViewById(R.id.tvPaymentType)
        val paymentTime: TextView = itemView.findViewById(R.id.tvPaymentTime)
        val amount: TextView = itemView.findViewById(R.id.tvAmount)
        val checkmark: ImageView = itemView.findViewById(R.id.ivCheckmark)

        init {
            itemView.setOnClickListener {
                val position = adapterPosition
                if (position != RecyclerView.NO_POSITION) {
                    // Pass transaction ID and transaction datetime (not formatted)
                    val transaction = transactions[position]
                    onItemClicked(transaction.number, transaction.time)
                }
            }
        }

        private val transactionId: TextView = itemView.findViewById(R.id.tvPaymentNumber)

        fun bind(transaction: Transaction) {
            transactionId.text = "Transaction ID: ${transaction.number}"
            amount.text = "₹${transaction.amount}"
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TransactionViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_transaction_summary, parent, false) // Ensure correct layout name
        return TransactionViewHolder(view)
    }

    override fun onBindViewHolder(holder: TransactionViewHolder, position: Int) {
        val transaction = transactions[position]
        holder.paymentNumber.text = transaction.number
        holder.paymentType.text = transaction.type

        // Format the time
        val formattedTime = formatDateTime(transaction.time)
        holder.paymentTime.text = formattedTime

        holder.amount.text = "₹${transaction.amount}" // Format amount properly
        holder.checkmark.setImageResource(transaction.checkIcon)

        holder.bind(transaction)
        holder.itemView.setOnClickListener {
            Log.d("TRANSACTEASE", "in view adapter ID : ${transaction.number}")
            // Pass transaction ID and transaction datetime (not formatted)
            onItemClicked(transaction.number, transaction.time)
        }
    }

    // Helper function to format date time
    private fun formatDateTime(timeString: String): String {
        val originalFormat = DateTimeFormatter.ISO_DATE_TIME
        val targetFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        val dateTime = LocalDateTime.parse(timeString, originalFormat)
        return dateTime.format(targetFormat)
    }

    override fun getItemCount(): Int = transactions.size
}