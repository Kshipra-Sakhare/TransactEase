package com.example.transact_ease.ui.activity

import AmountRangeFilter
import DateRangeFilter
import FilterList
import FilterValue
import TransactionFilter
import TransactionRequest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.Search_Transaction.TransactionResponse
import com.example.transact_ease.data.model.Transaction
import com.example.transact_ease.network.RetrofitClient
import com.example.transact_ease.ui.adapter.TransactionAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.gson.Gson
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat


class Transaction_History : AppCompatActivity() {
    // Track selection state for each filter type
    private var hasStatusSelection = false
    private var hasPaymentModeSelection = false
    private var hasAmountSelection = false
    private var debit_credit = false
    private val transactionList = mutableListOf<Transaction>()
    private var isFromDate = true
    private var isToDate = true
    private lateinit var transactionAdapter: TransactionAdapter


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transaction_history)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val statusChip: Chip = findViewById(R.id.statusFilterChip)
        val TransactionMode: Chip = findViewById(R.id.paymentModeFilterChip)
        val amountFilterChip: Chip = findViewById(R.id.amountFilterChip)
        val debit_creditChip: Chip = findViewById(R.id.debit_creditChip)


        // Default values for chips
        val defaultStatusText = "Status"
        val defaultPaymentModeText = "Transaction Method"
        val defaultAmountText = "Amount"
        val defaultdebit_creditText = "Debit/Credit"

        // Initialize chips with default text
        statusChip.text = defaultStatusText
        TransactionMode.text = defaultPaymentModeText
        amountFilterChip.text = defaultAmountText
        debit_creditChip.text = defaultdebit_creditText

        // Set up Status Filter
        var selectedStatus: String? = null
        statusChip.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.transaction_status, null)

            val cancel = view.findViewById<ImageView>(R.id.menuclose_ts)
            val cancelTs = view.findViewById<Button>(R.id.cancel_ts)
            val applyTs = view.findViewById<Button>(R.id.apply_ts)

            val checkBoxes = listOf(
                view.findViewById<CheckBox>(R.id.checkbox_successful),
                view.findViewById<CheckBox>(R.id.checkbox_failed),
                view.findViewById<CheckBox>(R.id.checkbox_cancelled)
            )

            // Restore previously selected filter
            checkBoxes.forEach { checkBox ->
                checkBox?.isChecked = checkBox?.text.toString() == selectedStatus
            }

            // Ensure only one checkbox is selected at a time
            checkBoxes.forEach { checkBox ->
                checkBox?.setOnCheckedChangeListener { selected, isChecked ->
                    if (isChecked) {
                        checkBoxes.forEach { otherCheckBox ->
                            if (otherCheckBox != selected) {
                                otherCheckBox?.isChecked = false
                            }
                        }
                    }
                }
            }

            cancel.setOnClickListener { dialog.dismiss() }
            cancelTs.setOnClickListener {
                selectedStatus = null
                hasStatusSelection = false
                statusChip.text = defaultStatusText
                statusChip.setChipBackgroundColorResource(R.color.default_chip_bg) // Reset to default
                dialog.dismiss()
            }

            applyTs.setOnClickListener {
                selectedStatus = checkBoxes.find { it?.isChecked == true }?.text.toString()
                hasStatusSelection = selectedStatus != null
                statusChip.text = if (hasStatusSelection) "Status Selected" else defaultStatusText

                // Change color if a filter is selected
                if (hasStatusSelection) {
                    statusChip.setChipBackgroundColorResource(R.color.selected_chip_bg)
                } else {
                    statusChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                }

                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }


        // Set up Payment Mode Filter
        var selectedPaymentModes: MutableList<String> = mutableListOf()
        TransactionMode.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.transaction_mode, null)

            val cancel = view.findViewById<ImageView>(R.id.menuclose_tm)
            val cancelTm = view.findViewById<Button>(R.id.cancel_tm)
            val applyTm = view.findViewById<Button>(R.id.apply_tm)

            val checkBoxes = listOf(
                view.findViewById<CheckBox>(R.id.checkbox_izzypay_qr),
                view.findViewById<CheckBox>(R.id.checkbox_izzypay_smartcard),
                view.findViewById<CheckBox>(R.id.checkbox_cash),
                view.findViewById<CheckBox>(R.id.checkbox_upi),
                view.findViewById<CheckBox>(R.id.checkbox_debit_credit_card)
            )

            // Restore previous selections
            checkBoxes.forEach { checkBox ->
                checkBox?.isChecked = selectedPaymentModes.contains(checkBox?.text.toString())
            }

            cancel.setOnClickListener { dialog.dismiss() }

            cancelTm.setOnClickListener {
                selectedPaymentModes.clear()
                hasPaymentModeSelection = false
                TransactionMode.text = defaultPaymentModeText
                TransactionMode.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }

            applyTm.setOnClickListener {
                selectedPaymentModes.clear()
                checkBoxes.forEach { checkBox ->
                    if (checkBox?.isChecked == true) {
                        selectedPaymentModes.add(checkBox.text.toString())
                    }
                }

                hasPaymentModeSelection = selectedPaymentModes.isNotEmpty()
                TransactionMode.text =
                    if (hasPaymentModeSelection) selectedPaymentModes.joinToString(", ") else defaultPaymentModeText

                // Change color if selected
                if (hasPaymentModeSelection) {
                    TransactionMode.setChipBackgroundColorResource(R.color.selected_chip_bg)
                } else {
                    TransactionMode.setChipBackgroundColorResource(R.color.default_chip_bg)
                }

                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }



        // Set up Amount Filter
        var selectedAmountRange: String? = null
        var selectedAmountMaxValue: Int? = null // Store the max value
        amountFilterChip.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.amount_layout, null)

            val cancel = view.findViewById<ImageView>(R.id.menuclose_amt)
            val cancelAm = view.findViewById<Button>(R.id.cancel_Am)
            val applyAm = view.findViewById<Button>(R.id.apply_Am)

            val checkBoxes = listOf(
                view.findViewById<CheckBox>(R.id.upto500),
                view.findViewById<CheckBox>(R.id.upto1000),
                view.findViewById<CheckBox>(R.id.upto2000),
                view.findViewById<CheckBox>(R.id.above2000)
            )

            // Restore previous selection
            checkBoxes.forEach { checkBox ->
                checkBox?.isChecked = checkBox?.text.toString() == selectedAmountRange
            }

            // Ensure only one checkbox is selected at a time
            checkBoxes.forEach { checkBox ->
                checkBox?.setOnCheckedChangeListener { selected, isChecked ->
                    if (isChecked) {
                        checkBoxes.forEach { otherCheckBox ->
                            if (otherCheckBox != selected) {
                                otherCheckBox?.isChecked = false
                            }
                        }
                    }
                }
            }

            cancel.setOnClickListener { dialog.dismiss() }
            cancelAm.setOnClickListener {
                selectedAmountRange = null
                selectedAmountMaxValue = null
                hasAmountSelection = false
                amountFilterChip.text = defaultAmountText
                amountFilterChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }

            applyAm.setOnClickListener {
                val selectedCheckBox = checkBoxes.find { it?.isChecked == true }
                selectedAmountRange = selectedCheckBox?.text.toString()

                // Extract max value from selected range
                selectedAmountMaxValue = when (selectedAmountRange) {
                    "0-500" -> 500
                    "500-1000" -> 1000
                    "1000-2000" -> 2000
                    "Above 2000" -> Int.MAX_VALUE // No limit for "Above 2000"
                    else -> null
                }

                hasAmountSelection = selectedAmountRange != null
                amountFilterChip.text =
                    if (hasAmountSelection) "Amount Selected" else defaultAmountText

                // Change color if selected
                if (hasAmountSelection) {
                    amountFilterChip.setChipBackgroundColorResource(R.color.selected_chip_bg)
                } else {
                    amountFilterChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                }

                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }

        val fromDateButton = findViewById<Button>(R.id.fromDateButton)
        val toDateButton = findViewById<Button>(R.id.toDateButton)

        // Date Picker
        var fromDate = ""
        var toDate = ""

// Date Picker for From Date
        fromDateButton.setOnClickListener {
            pickDateTime { selectedDateTime ->
                fromDate = selectedDateTime
                fromDateButton.text = selectedDateTime
            }
        }

// Date Picker for To Date
        toDateButton.setOnClickListener {
            pickDateTime { selectedDateTime ->
                toDate = selectedDateTime
                toDateButton.text = selectedDateTime
            }
        }

        // Set up Debit/Credit Filter
        var selectedTransactionType: String? = null
        debit_creditChip.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.debit_credit_layout, null)

            val cancel = view.findViewById<ImageView>(R.id.menuclose_DC)
            val cancelDC = view.findViewById<Button>(R.id.cancel_DC)
            val applyDC = view.findViewById<Button>(R.id.apply_DC)

            val checkBoxes = listOf(
                view.findViewById<CheckBox>(R.id.Debit),
                view.findViewById<CheckBox>(R.id.Credit)
            )

            // Restore previous selection
            checkBoxes.forEach { checkBox ->
                checkBox?.isChecked = checkBox?.text.toString() == selectedTransactionType
            }

            // Ensure only one checkbox is selected at a time
            checkBoxes.forEach { checkBox ->
                checkBox?.setOnCheckedChangeListener { selected, isChecked ->
                    if (isChecked) {
                        checkBoxes.forEach { otherCheckBox ->
                            if (otherCheckBox != selected) {
                                otherCheckBox?.isChecked = false
                            }
                        }
                    }
                }
            }

            cancel.setOnClickListener { dialog.dismiss() }
            cancelDC.setOnClickListener {
                selectedTransactionType = null
                debit_credit = false
                debit_creditChip.text = "Debit/Credit"
                debit_creditChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }

            applyDC.setOnClickListener {
                val selectedCheckBox = checkBoxes.find { it?.isChecked == true }
                selectedTransactionType = selectedCheckBox?.text.toString()

                debit_credit = selectedTransactionType != null
                debit_creditChip.text =
                    if (debit_credit) "Type Selected" else "Debit/Credit"

                // Change color if selected
                if (debit_credit) {
                    debit_creditChip.setChipBackgroundColorResource(R.color.selected_chip_bg)
                } else {
                    debit_creditChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                }

                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }


        val backarr = findViewById<ImageView>(R.id.backarrow)
        backarr.setOnClickListener {
            startActivity(Intent(this@Transaction_History, DashboardActivity::class.java))
            finish()
        }

        // Recyclerview
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) { /* Click Handler (if needed) */ }
        recyclerView.adapter = transactionAdapter


        // Search Transaction
        val searchBar: EditText
        val hitsearch: ImageView
        searchBar = findViewById(R.id.searchbar)
        hitsearch = findViewById(R.id.hitsearch)

        val applyFilters = findViewById<Button>(R.id.applyFiltersButton)
        applyFilters.setOnClickListener {
            val customerRefIdClass: FilterValue<String>
            val transactionIdClass: FilterValue<String>
            val transactionDateClass: DateRangeFilter
            val transactionAmountClass: AmountRangeFilter
            val transactionStatusClass: FilterValue<String>
            val paymentModeClass: FilterList<String>
            val debitCreditClass: FilterValue<String>

            customerRefIdClass = FilterValue(filterApplied = false, value = "")

            val transactionId = searchBar.text.toString().trim()
            if (transactionId.isNotEmpty()) {
                transactionIdClass = FilterValue(filterApplied = true, value = transactionId)
            } else {
                transactionIdClass = FilterValue(filterApplied = false, value = "")
            }


            if(fromDate!="" && toDate !=""){
                transactionDateClass = DateRangeFilter(filterApplied = true, fromValue=fromDate, toValue = toDate)
            }else if(fromDate != "" && toDate ==""){
                transactionDateClass = DateRangeFilter(filterApplied = true, fromValue=fromDate, toValue = "")
            }else if(fromDate == "" && toDate !=""){
                transactionDateClass = DateRangeFilter(filterApplied = true, fromValue="", toValue = toDate)
            }else{
                transactionDateClass = DateRangeFilter(filterApplied = false, fromValue="", toValue = "")
            }

            if (selectedAmountMaxValue != null) {
                transactionAmountClass = AmountRangeFilter(
                    filterApplied = true,
                    minValue = 0,
                    maxValue = selectedAmountMaxValue!!
                )
            } else {
                transactionAmountClass =
                    AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE)
            }

            if (selectedStatus != null) {
                transactionStatusClass = FilterValue(
                    filterApplied = true,
                    value = selectedStatus!!
                )
            } else {
                transactionStatusClass = FilterValue(
                    filterApplied = false,
                    value = "2"
                )
            }

            if(selectedTransactionType!=null){
                debitCreditClass = FilterValue(
                    filterApplied = true,
                    value = selectedTransactionType.toString()
                )
            }else{
                debitCreditClass = FilterValue(
                    filterApplied = false,
                    value = "Credit"
                )
            }

            if(selectedPaymentModes.size != 0){
                paymentModeClass = FilterList(filterApplied = true, values = selectedPaymentModes)
            }else{
                paymentModeClass = FilterList(filterApplied = false, values = selectedPaymentModes)
            }

            searchTransaction(customerRefIdClass, transactionIdClass, transactionDateClass, transactionAmountClass, transactionStatusClass, paymentModeClass, debitCreditClass)

        }


//        // Trigger API when the user clicks the search icon
//        hitsearch.setOnClickListener {
//            val transactionId = searchBar.text.toString().trim()
//            if (transactionId.isNotEmpty()) {
//                searchTransaction(customerRefIdClass = )
//            } else {
//                Toast.makeText(this, "Enter Transaction ID", Toast.LENGTH_SHORT).show()
//            }
//            true
//        }
    }

    private fun pickDateTime(onDateTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()

        // Show Date Picker
        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)

                // Show Time Picker after selecting the date
                val timePickerDialog = TimePickerDialog(
                    this,
                    { _, hour, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)

                        // Format Date & Time in required format: "yyyy-MM-ddTHH:mm:ss.SSS"
                        val formattedDateTime = String.format(
                            "%04d-%02d-%02dT%02d:%02d:%02d.%03d",
                            year, month + 1, day, hour, minute, 0, 0
                        )

                        // Pass the selected DateTime back
                        onDateTimeSelected(formattedDateTime)

                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                )

                timePickerDialog.show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.datePicker.maxDate = calendar.timeInMillis // Restrict future dates
        datePickerDialog.show()
    }

    private fun searchTransaction(customerRefIdClass: FilterValue<String>,
                                  transactionIdClass: FilterValue<String>,
                                  transactionDateClass: DateRangeFilter,
                                  transactionAmountClass: AmountRangeFilter,
                                  transactionStatusClass: FilterValue<String>,
                                  paymentModeClass: FilterList<String>,
                                  debitCreditClass: FilterValue<String>) {
        val sharedPreferences = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("JWT_TOKEN", null)
        if (token.isNullOrEmpty()) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        // Construct the request object
        val request = TransactionRequest(
            transaction = TransactionFilter(
                customerRefId = customerRefIdClass,
                transactionId = transactionIdClass,
                transactionDate = transactionDateClass,
                transactionAmount = transactionAmountClass,
                transactionStatus = transactionStatusClass,
                paymentMode = paymentModeClass,
                debitCredit = debitCreditClass
//                customerRefId = FilterValue(filterApplied = false, value = ""),
//                transactionId = FilterValue(filterApplied = true, value = transactionId),
//                transactionDate = DateRangeFilter(
//                    filterApplied = false,
//                    fromValue = "2025-01-22T05:20:00.247Z",
//                    toValue = "2025-02-22T05:20:00.247Z"
//                ),
//                transactionAmount = AmountRangeFilter(
//                    filterApplied = false,
//                    minValue = 0,
//                    maxValue = 50
//                ),
//                transactionStatus = FilterValue(filterApplied = false, value = "2"),
//                paymentMode = FilterList(filterApplied = true, values = listOf("IzzyPaySmartCard")),
//                debitCredit = FilterValue(filterApplied = false, value = "")
            )
        )

        val call = RetrofitClient.instance.getTransactionHistory("Bearer $token", request)
        call.enqueue(object : Callback<TransactionResponse> {
            override fun onResponse(
                call: Call<TransactionResponse>,
                response: Response<TransactionResponse>
            ) {
                var debitorcredit="Credit"
                if(debitCreditClass.filterApplied){
                    debitorcredit=debitCreditClass.value
                }
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.responseCode == "0") {
                            val transactions = it.responseData
                                .filter { transaction -> transaction.debitCredit == debitorcredit } // Filter only Credit transactions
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
                                    applicationContext,
                                    "No transactions found for this ID",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                // Update RecyclerView Data
                                Toast.makeText(this@Transaction_History, "LOADED", Toast.LENGTH_SHORT).show()
                                transactionList.clear()
                                transactionList.addAll(transactions)
                                transactionAdapter.notifyDataSetChanged()
                            }
                        } else {
                            Toast.makeText(
                                applicationContext,
                                "Error: ${it.responseDesc}",
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                } else {
                    Toast.makeText(
                        applicationContext,
                        "API Error: ${response.code()}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }

            override fun onFailure(call: Call<TransactionResponse>, t: Throwable) {
                Toast.makeText(applicationContext, "Network Error: ${t.message}", Toast.LENGTH_LONG)
                    .show()
            }
        })
    }


}