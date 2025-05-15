package com.example.transact_ease.ui.adapters

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.transact_ease.ui.activities.TransactionReportFragment
import com.example.transact_ease.ui.fragments.SettlementReportFragment

class ReportPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {
    override fun getItemCount(): Int = 2

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> SettlementReportFragment()
            1 -> TransactionReportFragment()
            else -> throw IllegalStateException("Invalid position")
        }
    }
}