package com.example.transact_ease.ui.adapters


import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.FAQ.FAQ

class FAQAdapter(private val faqList: List<FAQ>) : RecyclerView.Adapter<FAQAdapter.FAQViewHolder>() {

    inner class FAQViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val questionTextView: TextView = view.findViewById(R.id.questionTextView)
        val answerTextView: TextView = view.findViewById(R.id.answerTextView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FAQViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_faq, parent, false)
        return FAQViewHolder(view)
    }

    override fun onBindViewHolder(holder: FAQViewHolder, position: Int) {
        val faq = faqList[position]
        holder.questionTextView.text = faq.question
        holder.answerTextView.text = faq.answer

        // Show or hide the answer based on isExpanded
        holder.answerTextView.visibility = if (faq.isExpanded) View.VISIBLE else View.GONE
        holder.questionTextView.setCompoundDrawablesRelativeWithIntrinsicBounds(
            0, 0, if (faq.isExpanded) R.drawable.ic_expand_less else R.drawable.ic_expand_more, 0
        )

        // Toggle expansion on click
        holder.itemView.setOnClickListener {
            faq.isExpanded = !faq.isExpanded
            notifyItemChanged(position)
        }
    }

    override fun getItemCount(): Int = faqList.size
}
