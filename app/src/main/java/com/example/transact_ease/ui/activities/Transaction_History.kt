package com.example.transact_ease.ui.activities

import AmountRangeFilter
import DateRangeFilter
import FilterList
import FilterValue
import TransactionFilter
import TransactionRequest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.icu.util.TimeZone
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.TransactionSummary.Transaction
import com.example.transact_ease.ui.adapters.TransactionAdapter
import com.example.transact_ease.utils.TransactionHelper
import com.example.transact_ease.utils.TransactionHelper.searchTransaction
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.gson.Gson
import java.util.Locale
import android.view.inputmethod.InputMethodManager
import android.content.Context
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter


class Transaction_History : AppCompatActivity() {
    // Track selection state for each filter type
    private var hasStatusSelection = false
    private var hasPaymentModeSelection = false
    private var hasAmountSelection = false
    private var debit_credit = false
    private lateinit var fromDateTime:String
    private lateinit var toDateTime:String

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

        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

        // From: Today at 00:00
        fromDateTime = LocalDateTime.now().with(LocalTime.MIDNIGHT).format(formatter)

        // To: Current time
        toDateTime = LocalDateTime.now().format(formatter)


        // Initialize RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) {transactionId ->
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionId",transactionId)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        loadDefaultTransactions()

        val statusChip: Chip = findViewById(R.id.statusFilterChip)
        val TransactionMode: Chip = findViewById(R.id.paymentModeFilterChip)
        val amountFilterChip: Chip = findViewById(R.id.amountFilterChip)
        val debit_creditChip: Chip = findViewById(R.id.debit_creditChip)


        // Default values for chips
        val defaultStatusText = "Transaction Status"
        val defaultPaymentModeText = "Transaction Mode"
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
                val selectedCheckBox = checkBoxes.find { it?.isChecked == true }
                selectedStatus = selectedCheckBox?.text.toString()
                hasStatusSelection = selectedStatus != null

                // Update the chip text to show the selected status name
                statusChip.text = if (hasStatusSelection) selectedStatus else defaultStatusText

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

            // Map to clean payment mode values
            val paymentModeMap = mapOf(
                "IzzyPay QR" to "IzzyPayQR",
                "IzzyPay SmartCard" to "IzzyPaySmartCard",
                "Cash" to "Cash",
                "UPI" to "UPI",
                "Debit/Credit Card" to "DebitCreditCard"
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
                        // Use mapped clean value
                        paymentModeMap[checkBox.text.toString()]?.let { cleanValue ->
                            selectedPaymentModes.add(cleanValue)
                        }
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

                // Extract max value from selected range for filtering logic
                selectedAmountMaxValue = when (selectedAmountRange) {
                    "0-500" -> 500
                    "500-1000" -> 1000
                    "1000-2000" -> 2000
                    "Above 2000" -> Int.MAX_VALUE // No limit for "Above 2000"
                    else -> null
                }

                hasAmountSelection = selectedAmountRange != null

                // Update chip text to show the complete selected range
                // Use the text directly from the checkbox
                amountFilterChip.text = if (hasAmountSelection) {
                    // Get the text directly from the selected checkbox
                    selectedCheckBox?.text.toString()
                } else {
                    defaultAmountText
                }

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

                // Update chip text to show the selected transaction type
                debit_creditChip.text = if (debit_credit) {
                    selectedCheckBox?.text.toString() // Displays "Debit" or "Credit"
                } else {
                    "Debit/Credit" // Default text
                }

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

//        // Recyclerview
//        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
//        recyclerView.layoutManager = LinearLayoutManager(this)
//        transactionAdapter = TransactionAdapter(transactionList) { /* Click Handler (if needed) */ }
//        recyclerView.adapter = transactionAdapter


        val applyFilters = findViewById<Button>(R.id.applyFiltersButton)
        applyFilters.setOnClickListener {
            val request = TransactionRequest(
                transaction = TransactionFilter(
                    customerRefId = FilterValue(filterApplied = false, value = ""),
                    transactionId = FilterValue(filterApplied = false, value = ""),
                    transactionDate = DateRangeFilter(
                        filterApplied = fromDate.isNotEmpty() || toDate.isNotEmpty(),
                        fromValue = fromDate.ifEmpty { fromDateTime },
                        toValue = toDate.ifEmpty { toDateTime }
                    ),
                    transactionAmount = AmountRangeFilter(
                        filterApplied = selectedAmountMaxValue != null,
                        minValue = 0,
                        maxValue = selectedAmountMaxValue ?: Int.MAX_VALUE
                    ),
                    transactionStatus = FilterValue(
                        filterApplied = selectedStatus != null,
                        value = selectedStatus ?: ""
                    ),
                    paymentMode = FilterList(
                        filterApplied = selectedPaymentModes.isNotEmpty(),
                        values = selectedPaymentModes
                    ),
                    debitCredit = FilterValue(
                        filterApplied = selectedTransactionType != null,
                        value = selectedTransactionType ?: ""
                    )
                )
            )

            // Add logging to see exact payload
            Log.d("TransactionRequest", "Request Payload: ${Gson().toJson(request)}")

            TransactionHelper.searchTransaction(
                this,
                customerRefIdClass = FilterValue(filterApplied = false, value = ""),
                transactionIdClass = FilterValue(filterApplied = false, value = ""),
                transactionDateClass = DateRangeFilter(
                    filterApplied = fromDate.isNotEmpty() || toDate.isNotEmpty(),
                    fromValue = fromDate.ifEmpty { fromDateTime },
                    toValue = toDate.ifEmpty { toDateTime }
                ),
                transactionAmountClass = AmountRangeFilter(
                    filterApplied = selectedAmountMaxValue != null,
                    minValue = 0,
                    maxValue = selectedAmountMaxValue ?: Int.MAX_VALUE
                ),
                transactionStatusClass = FilterValue(
                    filterApplied = selectedStatus != null,
                    value = selectedStatus ?: ""
                ),
                paymentModeClass = FilterList(
                    filterApplied = selectedPaymentModes.isNotEmpty(),
                    values = selectedPaymentModes
                ),
                debitCreditClass = FilterValue(
                    filterApplied = selectedTransactionType != null,
                    value = selectedTransactionType ?: ""
                ),
                transactionList = transactionList,
                transactionAdapter = transactionAdapter
            )
        }

        // Trigger API when the user clicks the search icon
        val searchBarCard = findViewById<MaterialCardView>(R.id.searchBarCard)
        val searchView = findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView)

// Set search view properties without automatically showing keyboard
        searchView.isIconified = false
        searchView.clearFocus() // This prevents automatic keyboard popup

// Make the card clickable to focus the search view
        searchBarCard.setOnClickListener {
            searchView.requestFocus()
            // Show keyboard when explicitly clicked
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(searchView, InputMethodManager.SHOW_IMPLICIT)
        }

// Set proper search query listener
        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                if (!query.isNullOrEmpty()) {
                    searchTransaction(
                        context = this@Transaction_History,
                        customerRefIdClass = FilterValue(filterApplied = false, value = ""),
                        transactionIdClass = FilterValue(filterApplied = true, value = query),
                        transactionDateClass = DateRangeFilter(filterApplied = false, fromValue = fromDateTime, toValue = toDateTime),
                        transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
                        transactionStatusClass = FilterValue(filterApplied = false, value = ""),
                        paymentModeClass = FilterList(filterApplied = false, values = listOf("")),
                        debitCreditClass = FilterValue(filterApplied = false, value = ""),
                        transactionList = transactionList,
                        transactionAdapter = transactionAdapter
                    )

                    // Hide keyboard after submitting search
                    val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                    imm.hideSoftInputFromWindow(searchView.windowToken, 0)
                } else {
                    Toast.makeText(this@Transaction_History, "Enter Transaction ID", Toast.LENGTH_SHORT).show()
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                // Handle the clear button (X) being clicked
                if (newText.isNullOrEmpty()) {
                    // Reset to normal state if X is clicked and SearchView is cleared
                    loadDefaultTransactions()
                }
                return true
            }
        })

// Handle the close button explicitly
        val closeButton = searchView.findViewById<ImageView>(androidx.appcompat.R.id.search_close_btn)
        closeButton?.setOnClickListener {
            // Clear the text
            searchView.setQuery("", false)

            // Clear focus and hide keyboard
            searchView.clearFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(searchView.windowToken, 0)

            // Reset to normal state - load default transactions
            loadDefaultTransactions()
        }
    }

    private fun loadDefaultTransactions() {


        Log.d("DATETIME", "From Date time : $fromDateTime \n To Date time: $toDateTime")

        // Load all transactions by default
        searchTransaction(
            this,
            customerRefIdClass = FilterValue(filterApplied = false, value = ""),
            transactionIdClass = FilterValue(filterApplied = false, value = ""),
            transactionDateClass = DateRangeFilter(filterApplied = true, fromValue = fromDateTime, toValue = toDateTime),
            transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
            transactionStatusClass = FilterValue(filterApplied = false, value = ""),
            paymentModeClass = FilterList(filterApplied = false, values = listOf("")),
            debitCreditClass = FilterValue(filterApplied = false, value = ""),
            transactionList = transactionList,  // Pass your list
            transactionAdapter = transactionAdapter // Pass your adapter
        )
    }


    private fun pickDateTime(onDateTimeSelected: (String) -> Unit) {
        val calendar = Calendar.getInstance()

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, day ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, day)

                val timePickerDialog = TimePickerDialog(
                    this,
                    { _, hour, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)

                        // Use ISO 8601 format with 'Z' for UTC
                        val formattedDateTime = SimpleDateFormat(
                            "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
                            Locale.getDefault()
                        ).apply {
                            timeZone = TimeZone.getTimeZone("UTC")
                        }.format(calendar.time)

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

        datePickerDialog.datePicker.maxDate = calendar.timeInMillis
        datePickerDialog.show()
    }

    fun onBackButtonClicked(view: View) {
        val intent = Intent(this@Transaction_History, DashboardActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }
}