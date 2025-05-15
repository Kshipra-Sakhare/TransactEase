package com.example.transact_ease.ui.activities

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.findNavController
import androidx.viewpager2.widget.ViewPager2
import com.example.transact_ease.R
import com.example.transact_ease.ui.adapters.ReportPagerAdapter
import com.example.transact_ease.utils.DateRangeManager
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ReportFragment : Fragment() {

    private lateinit var searchView: SearchView
    private lateinit var fromDateEditText: EditText
    private lateinit var toDateEditText: EditText
    private lateinit var applyFilterButton: Button
    private lateinit var downloadButton: Button
    private lateinit var printButton: Button

    private val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    private val fromCalendar = Calendar.getInstance()
    private val toCalendar = Calendar.getInstance()

    private val TAG = "ReportFragment"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d(TAG, "onCreateView: Initializing ReportFragment view")
        val view = inflater.inflate(R.layout.activity_report_fragment, container, false)

        // Initialize views
        Log.d(TAG, "Initializing UI components")
        val viewPager = view.findViewById<ViewPager2>(R.id.viewPager)
        val tabLayout = view.findViewById<TabLayout>(R.id.tabLayout)
        val backButton = view.findViewById<ImageButton>(R.id.backButton)
        searchView = view.findViewById(R.id.searchTransactionId)
        fromDateEditText = view.findViewById(R.id.tvFromDate)
        toDateEditText = view.findViewById(R.id.tvToDate)
        applyFilterButton = view.findViewById(R.id.btnApplyFilter)
        downloadButton = view.findViewById(R.id.ivDownload)
        printButton = view.findViewById(R.id.ivPrint)

        // Set up ViewPager
        Log.d(TAG, "Setting up ViewPager with ReportPagerAdapter")
        val adapter = ReportPagerAdapter(this)
        viewPager.adapter = adapter
        TabLayoutMediator(tabLayout, viewPager) { tab, position ->
            tab.text = if (position == 0) "Settlement Report" else "Transaction Report"
        }.attach()

        // Force white color for both selected and unselected tabs
        tabLayout.setTabTextColors(android.graphics.Color.WHITE, android.graphics.Color.WHITE)

        // Set up back button
        backButton.setOnClickListener {
            Log.d(TAG, "Back button clicked")
            view.findNavController().navigateUp()
        }

        // Set up search
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                query?.let {
                    Log.d(TAG, "Search query submitted: $it")
//                    viewModel.setSearchQuery(it)
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                newText?.let {
                    Log.d(TAG, "Search query changed: $it")
//                    viewModel.setSearchQuery(it)
                }
                return true
            }
        })

        // Set default values for date fields
        Log.d(TAG, "Setting default date values")
        setDefaultDateValues()

        // Set up date pickers
        fromDateEditText.setOnClickListener {
            Log.d(TAG, "From date EditText clicked")
            showDateTimePicker(fromCalendar, fromDateEditText, true)
        }

        toDateEditText.setOnClickListener {
            Log.d(TAG, "To date EditText clicked")
            showDateTimePicker(toCalendar, toDateEditText, false)
        }

        // Set up apply filter button
        applyFilterButton.setOnClickListener {
            Log.d(TAG, "Apply filter button clicked")
            val fromDate = fromDateEditText.text.toString()
            val toDate = toDateEditText.text.toString()
            if (fromDate.isNotEmpty() && toDate.isNotEmpty()) {
                Log.d(TAG, "Applying date filter: from=$fromDate, to=$toDate")
//                viewModel.setDateRange(fromDate, toDate)
                applyDateFilter(fromDate, toDate)
            } else {
                Log.w(TAG, "Date fields empty, showing toast")
                Toast.makeText(context, "Please select both dates", Toast.LENGTH_SHORT).show()
            }
        }

        // Set up action buttons
        downloadButton.setOnClickListener {
            Log.d(TAG, "Download button clicked")
            Toast.makeText(context, "Download clicked", Toast.LENGTH_SHORT).show()
        }

        printButton.setOnClickListener {
            Log.d(TAG, "Print button clicked")
            Toast.makeText(context, "Print clicked", Toast.LENGTH_SHORT).show()
        }

        Log.d(TAG, "View creation completed")
        return view
    }

    private fun setDefaultDateValues() {
        Log.d(TAG, "Setting default date values for calendars")
        // Reset the DateRangeManager to defaults
        DateRangeManager.resetToDefault()

        // Update UI
        fromDateEditText.setText(DateRangeManager.getDisplayFromDate())
        toDateEditText.setText(DateRangeManager.getDisplayToDate())

        Log.d(TAG, "Default dates set: from=${fromDateEditText.text}, to=${toDateEditText.text}")
    }

    private fun showDateTimePicker(calendar: Calendar, editText: EditText, isFromDate: Boolean) {
        Log.d(TAG, "Showing DateTimePicker for ${if (isFromDate) "from" else "to"} date")
        DatePickerDialog(
            requireContext(),
            { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)

                val initialHour = if (isFromDate) 0 else calendar.get(Calendar.HOUR_OF_DAY)
                val initialMinute = if (isFromDate) 0 else calendar.get(Calendar.MINUTE)

                TimePickerDialog(
                    requireContext(),
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)

                        // Update the appropriate date in DateRangeManager
                        if (isFromDate) {
                            DateRangeManager.fromDate = calendar.clone() as Calendar
                        } else {
                            DateRangeManager.toDate = calendar.clone() as Calendar
                        }

                        // Update UI
                        editText.setText(DateRangeManager.displayDateFormat.format(calendar.time))
                        Log.d(TAG, "DateTime selected: ${editText.text}")
                    },
                    initialHour,
                    initialMinute,
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun applyDateFilter(fromDate: String, toDate: String) {
        Log.d(TAG, "Applying date filter with fromDate=$fromDate, toDate=$toDate")
        val query = searchView.query.toString()
        Log.d(TAG, "Search query for filter: $query")

        // Retrieve JWT token from SharedPreferences with correct file name and key
        val sharedPreferences = requireContext().getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("JWT_TOKEN", "") ?: ""

        if (token.isEmpty()) {
            Log.e(TAG, "Authentication token not found in AuthPrefs")
            Toast.makeText(context, "Authentication token not found", Toast.LENGTH_SHORT).show()
            return
        }

        Log.d(TAG, "Retrieved token successfully, length: ${token.length}")

        // The key change - now we're not just logging, but telling the adapter to update
        // This notifies the ViewPager's current fragment to reload with new date range
        val pagerAdapter = view?.findViewById<ViewPager2>(R.id.viewPager)?.adapter as? ReportPagerAdapter
        pagerAdapter?.notifyFilterApplied(query)
    }

}