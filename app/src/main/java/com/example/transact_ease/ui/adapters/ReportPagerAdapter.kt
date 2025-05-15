package com.example.transact_ease.ui.adapters

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.transact_ease.ui.activities.TransactionReportFragment
import com.example.transact_ease.ui.fragments.SettlementReportFragment

class ReportPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    private var settlementReportFragment: SettlementReportFragment? = null
    private var transactionReportFragment: TransactionReportFragment? = null

    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return if (position == 0) {
            SettlementReportFragment().also { settlementReportFragment = it }
        } else {
            TransactionReportFragment().also { transactionReportFragment = it }
        }
    }

    // New method to notify fragments when filter is applied
    fun notifyFilterApplied(searchQuery: String) {
        // Update transaction report fragment
        transactionReportFragment?.let { fragment ->
            fragment.setSearchQuery(searchQuery)
            // Uses the shared DateRangeManager
            fragment.applyDateFilter()
        }

        // Similarly for settlement fragment if needed
        settlementReportFragment?.let { fragment ->
            // Implement similar logic for settlement report if needed
        }
    }
}