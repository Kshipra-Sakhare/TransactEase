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
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.TransactionHelper.searchTransaction
import com.example.transact_ease.utils.LanguageManager
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.gson.Gson
import java.util.Locale
import android.view.inputmethod.InputMethodManager
import android.content.Context
import com.example.transact_ease.utils.TransactionUtils
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class Transaction_History : AppCompatActivity() {
    // Track selection state for each filter type
    private var hasStatusSelection = false
    private var hasPaymentModeSelection = false
    private var hasAmountSelection = false
    private var debit_credit = false
    private lateinit var fromDateTime: String
    private lateinit var toDateTime: String

    private val transactionList = mutableListOf<Transaction>()
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var languageManager: LanguageManager
    private lateinit var currentLanguage: String

    val TAG = "TransactEase"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transaction_history)

        // Initialize LanguageManager
        languageManager = LanguageManager(this)
        currentLanguage = languageManager.getLanguageCode()
        Log.d(TAG, "Current language: $currentLanguage")

        // Update UI texts with translations
        updateUITexts()

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
        fromDateTime = LocalDateTime.now().with(LocalTime.MIDNIGHT).format(formatter)
        toDateTime = LocalDateTime.now().format(formatter)

        // Initialize RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) { transactionId, transactionDateTime ->
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionId", transactionId)
            intent.putExtra("transactionDateTime", transactionDateTime)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        loadDefaultTransactions()

        val statusChip: Chip = findViewById(R.id.statusFilterChip)
        val transactionMode: Chip = findViewById(R.id.paymentModeFilterChip)
        val amountFilterChip: Chip = findViewById(R.id.amountFilterChip)
        val debitCreditChip: Chip = findViewById(R.id.debit_creditChip)

        // Set up Status Filter
        var selectedStatus: String? = null
        statusChip.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.transaction_status, null)

            val cancel = view.findViewById<ImageView>(R.id.menuclose_ts)
            val cancelTs = view.findViewById<Button>(R.id.cancel_ts)
            val applyTs = view.findViewById<Button>(R.id.apply_ts)

            // Update bottom sheet texts with translations
            view.findViewById<CheckBox>(R.id.checkbox_successful).text =
                LanguageUtils.getString(this, "transaction_history.status.successful")
            view.findViewById<CheckBox>(R.id.checkbox_failed).text =
                LanguageUtils.getString(this, "transaction_history.status.failed")
            view.findViewById<CheckBox>(R.id.checkbox_cancelled).text =
                LanguageUtils.getString(this, "transaction_history.status.cancelled")
            cancelTs.text = LanguageUtils.getString(this, "transaction_history.cancel")
            applyTs.text = LanguageUtils.getString(this, "transaction_history.apply")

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
                statusChip.text = LanguageUtils.getString(this, "transaction_history.status_filter")
                statusChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }

            applyTs.setOnClickListener {
                val selectedCheckBox = checkBoxes.find { it?.isChecked == true }
                selectedStatus = selectedCheckBox?.text.toString()
                hasStatusSelection = selectedStatus != null
                statusChip.text = if (hasStatusSelection) selectedStatus else LanguageUtils.getString(this, "transaction_history.status_filter")
                statusChip.setChipBackgroundColorResource(
                    if (hasStatusSelection) R.color.selected_chip_bg else R.color.default_chip_bg
                )
                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }

        // Set up Payment Mode Filter
        var selectedPaymentModes: MutableList<String> = mutableListOf()
        transactionMode.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.transaction_mode, null)

            val cancel = view.findViewById<ImageView>(R.id.menuclose_tm)
            val cancelTm = view.findViewById<Button>(R.id.cancel_tm)
            val applyTm = view.findViewById<Button>(R.id.apply_tm)

            // Update bottom sheet texts with translations
            view.findViewById<CheckBox>(R.id.checkbox_izzypay_qr).text =
                LanguageUtils.getString(this, "transaction_history.payment_mode.izzypay_qr")
            view.findViewById<CheckBox>(R.id.checkbox_izzypay_smartcard).text =
                LanguageUtils.getString(this, "transaction_history.payment_mode.izzypay_smartcard")
            view.findViewById<CheckBox>(R.id.checkbox_cash).text =
                LanguageUtils.getString(this, "transaction_history.payment_mode.cash")
            view.findViewById<CheckBox>(R.id.checkbox_upi).text =
                LanguageUtils.getString(this, "transaction_history.payment_mode.upi")
            view.findViewById<CheckBox>(R.id.checkbox_debit_credit_card).text =
                LanguageUtils.getString(this, "transaction_history.payment_mode.debit_credit_card")
            cancelTm.text = LanguageUtils.getString(this, "transaction_history.cancel")
            applyTm.text = LanguageUtils.getString(this, "transaction_history.apply")

            val checkBoxes = listOf(
                view.findViewById<CheckBox>(R.id.checkbox_izzypay_qr),
                view.findViewById<CheckBox>(R.id.checkbox_izzypay_smartcard),
                view.findViewById<CheckBox>(R.id.checkbox_cash),
                view.findViewById<CheckBox>(R.id.checkbox_upi),
                view.findViewById<CheckBox>(R.id.checkbox_debit_credit_card)
            )

            // Map to clean payment mode values
            val paymentModeMap = mapOf(
                LanguageUtils.getString(this, "transaction_history.payment_mode.izzypay_qr") to "IzzyPayQR",
                LanguageUtils.getString(this, "transaction_history.payment_mode.izzypay_smartcard") to "IzzyPaySmartCard",
                LanguageUtils.getString(this, "transaction_history.payment_mode.cash") to "Cash",
                LanguageUtils.getString(this, "transaction_history.payment_mode.upi") to "UPI",
                LanguageUtils.getString(this, "transaction_history.payment_mode.debit_credit_card") to "DebitCreditCard"
            )

            // Restore previous selections
            checkBoxes.forEach { checkBox ->
                checkBox?.isChecked = selectedPaymentModes.contains(paymentModeMap[checkBox?.text.toString()])
            }

            cancel.setOnClickListener { dialog.dismiss() }
            cancelTm.setOnClickListener {
                selectedPaymentModes.clear()
                hasPaymentModeSelection = false
                transactionMode.text = LanguageUtils.getString(this, "transaction_history.payment_mode_filter")
                transactionMode.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }

            applyTm.setOnClickListener {
                selectedPaymentModes.clear()
                checkBoxes.forEach { checkBox ->
                    if (checkBox?.isChecked == true) {
                        paymentModeMap[checkBox.text.toString()]?.let { cleanValue ->
                            selectedPaymentModes.add(cleanValue)
                        }
                    }
                }
                hasPaymentModeSelection = selectedPaymentModes.isNotEmpty()
                transactionMode.text = if (hasPaymentModeSelection) selectedPaymentModes.joinToString(", ") else LanguageUtils.getString(this, "transaction_history.payment_mode_filter")
                transactionMode.setChipBackgroundColorResource(
                    if (hasPaymentModeSelection) R.color.selected_chip_bg else R.color.default_chip_bg
                )
                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }

        // Set up Amount Filter
        var selectedAmountRange: String? = null
        var selectedAmountMaxValue: Int? = null
        amountFilterChip.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.amount_layout, null)

            val cancel = view.findViewById<ImageView>(R.id.menuclose_amt)
            val cancelAm = view.findViewById<Button>(R.id.cancel_Am)
            val applyAm = view.findViewById<Button>(R.id.apply_Am)

            // Update bottom sheet texts with translations
            view.findViewById<CheckBox>(R.id.upto500).text =
                LanguageUtils.getString(this, "transaction_history.amount.upto500")
            view.findViewById<CheckBox>(R.id.upto1000).text =
                LanguageUtils.getString(this, "transaction_history.amount.upto1000")
            view.findViewById<CheckBox>(R.id.upto2000).text =
                LanguageUtils.getString(this, "transaction_history.amount.upto2000")
            view.findViewById<CheckBox>(R.id.above2000).text =
                LanguageUtils.getString(this, "transaction_history.amount.above2000")
            cancelAm.text = LanguageUtils.getString(this, "transaction_history.cancel")
            applyAm.text = LanguageUtils.getString(this, "transaction_history.apply")

            val checkBoxes = listOf(
                view.findViewById<CheckBox>(R.id.upto500),
                view.findViewById<CheckBox>(R.id.upto1000),
                view.findViewById<CheckBox>(R.id.upto2000),
                view.findViewById<CheckBox>(R.id.above2000)
            )

            // Map translated text to range values
            val amountRangeMap = mapOf(
                LanguageUtils.getString(this, "transaction_history.amount.upto500") to 500,
                LanguageUtils.getString(this, "transaction_history.amount.upto1000") to 1000,
                LanguageUtils.getString(this, "transaction_history.amount.upto2000") to 2000,
                LanguageUtils.getString(this, "transaction_history.amount.above2000") to Int.MAX_VALUE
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
                amountFilterChip.text = LanguageUtils.getString(this, "transaction_history.amount_filter")
                amountFilterChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }

            applyAm.setOnClickListener {
                val selectedCheckBox = checkBoxes.find { it?.isChecked == true }
                selectedAmountRange = selectedCheckBox?.text.toString()
                selectedAmountMaxValue = amountRangeMap[selectedAmountRange]
                hasAmountSelection = selectedAmountRange != null
                amountFilterChip.text = if (hasAmountSelection) selectedAmountRange else LanguageUtils.getString(this, "transaction_history.amount_filter")
                amountFilterChip.setChipBackgroundColorResource(
                    if (hasAmountSelection) R.color.selected_chip_bg else R.color.default_chip_bg
                )
                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }

        // Set up Debit/Credit Filter
        var selectedTransactionType: String? = null
        debitCreditChip.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.debit_credit_layout, null)

            val cancel = view.findViewById<ImageView>(R.id.menuclose_DC)
            val cancelDC = view.findViewById<Button>(R.id.cancel_DC)
            val applyDC = view.findViewById<Button>(R.id.apply_DC)

            // Update bottom sheet texts with translations
            view.findViewById<CheckBox>(R.id.Debit).text =
                LanguageUtils.getString(this, "transaction_history.debit")
            view.findViewById<CheckBox>(R.id.Credit).text =
                LanguageUtils.getString(this, "transaction_history.credit")
            cancelDC.text = LanguageUtils.getString(this, "transaction_history.cancel")
            applyDC.text = LanguageUtils.getString(this, "transaction_history.apply")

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
                debitCreditChip.text = LanguageUtils.getString(this, "transaction_history.debit_credit_filter")
                debitCreditChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }

            applyDC.setOnClickListener {
                val selectedCheckBox = checkBoxes.find { it?.isChecked == true }
                selectedTransactionType = selectedCheckBox?.text.toString()
                debit_credit = selectedTransactionType != null
                debitCreditChip.text = if (debit_credit) selectedTransactionType else LanguageUtils.getString(this, "transaction_history.debit_credit_filter")
                debitCreditChip.setChipBackgroundColorResource(
                    if (debit_credit) R.color.selected_chip_bg else R.color.default_chip_bg
                )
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

        fromDateButton.setOnClickListener {
            pickDateTime { selectedDateTime ->
                fromDate = selectedDateTime
                // Format the date for display in IST
                val displayDate = TransactionUtils.formatToIST(selectedDateTime)
                fromDateButton.text = displayDate
            }
        }

        toDateButton.setOnClickListener {
            pickDateTime { selectedDateTime ->
                toDate = selectedDateTime
                // Format the date for display in IST
                val displayDate = TransactionUtils.formatToIST(selectedDateTime)
                toDateButton.text = displayDate
            }
        }

        val searchBarCard = findViewById<MaterialCardView>(R.id.searchBarCard)
        val searchView = findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView)

        searchView.isIconified = false
        searchView.clearFocus()

        searchBarCard.setOnClickListener {
            searchView.requestFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.showSoftInput(searchView, InputMethodManager.SHOW_IMPLICIT)
        }
        
        var txn_id =""


        searchView.setOnQueryTextListener(object : androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                // Optional: Hide keyboard on submit
                val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.hideSoftInputFromWindow(searchView.windowToken, 0)
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                if (newText.isNullOrEmpty()) {
                    loadDefaultTransactions()  // Load full list if search cleared
                } else {
                    val txn_id = newText.trim()

                    val transactionFilter = TransactionFilter(
                        customerRefId = FilterValue(false, ""),
                        transactionId = FilterValue(true, txn_id),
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

                    searchTransaction(
                        context = this@Transaction_History,
                        customerRefIdClass = FilterValue(false, ""),
                        transactionIdClass = transactionFilter.transactionId,
                        transactionDateClass = transactionFilter.transactionDate,
                        transactionAmountClass = transactionFilter.transactionAmount,
                        transactionStatusClass = transactionFilter.transactionStatus,
                        paymentModeClass = transactionFilter.paymentMode,
                        debitCreditClass = transactionFilter.debitCredit,
                        transactionList = transactionList,
                        transactionAdapter = transactionAdapter
                    )
                }
                return true
            }
        })


        val applyFilters = findViewById<Button>(R.id.applyFiltersButton)
        applyFilters.setOnClickListener {
            Log.d(TAG, "TXN_ID : $txn_id")

            val transactionFilter = TransactionFilter(
                customerRefId = FilterValue(false, ""),
                transactionId = FilterValue(txn_id.isNotEmpty(), txn_id),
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

            val request = TransactionRequest(transaction = transactionFilter)
            Log.d("TransactionRequest", "Request Payload: ${Gson().toJson(request)}")

            searchTransaction(
                this,
                customerRefIdClass = FilterValue(false, ""),
                transactionIdClass = FilterValue(txn_id.isNotEmpty(), txn_id),
                transactionDateClass = transactionFilter.transactionDate,
                transactionAmountClass = transactionFilter.transactionAmount,
                transactionStatusClass = transactionFilter.transactionStatus,
                paymentModeClass = transactionFilter.paymentMode,
                debitCreditClass = transactionFilter.debitCredit,
                transactionList = transactionList,
                transactionAdapter = transactionAdapter
            )
        }


        val closeButton = searchView.findViewById<ImageView>(androidx.appcompat.R.id.search_close_btn)
        closeButton?.setOnClickListener {
            searchView.setQuery("", false)
            searchView.clearFocus()
            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(searchView.windowToken, 0)
            loadDefaultTransactions()
        }
    }

    private fun updateUITexts() {
        // Update main layout texts
        findViewById<Chip>(R.id.statusFilterChip).text =
            LanguageUtils.getString(this, "transaction_history.status_filter")
        findViewById<Chip>(R.id.paymentModeFilterChip).text =
            LanguageUtils.getString(this, "transaction_history.payment_mode_filter")
        findViewById<Chip>(R.id.amountFilterChip).text =
            LanguageUtils.getString(this, "transaction_history.amount_filter")
        findViewById<Chip>(R.id.debit_creditChip).text =
            LanguageUtils.getString(this, "transaction_history.debit_credit_filter")
        findViewById<Button>(R.id.fromDateButton).text =
            LanguageUtils.getString(this, "transaction_history.from_date")
        findViewById<Button>(R.id.toDateButton).text =
            LanguageUtils.getString(this, "transaction_history.to_date")
        findViewById<Button>(R.id.applyFiltersButton).text =
            LanguageUtils.getString(this, "transaction_history.apply_filters")
        findViewById<androidx.appcompat.widget.SearchView>(R.id.searchView).queryHint =
            LanguageUtils.getString(this, "transaction_history.search_hint")
    }

    private fun loadDefaultTransactions() {
        Log.d("DATETIME", "From Date time : $fromDateTime \n To Date time: $toDateTime")
        searchTransaction(
            this,
            customerRefIdClass = FilterValue(filterApplied = false, value = ""),
            transactionIdClass = FilterValue(filterApplied = false, value = ""),
            transactionDateClass = DateRangeFilter(filterApplied = true, fromValue = fromDateTime, toValue = toDateTime),
            transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
            transactionStatusClass = FilterValue(filterApplied = false, value = ""),
            paymentModeClass = FilterList(filterApplied = false, values = listOf("")),
            debitCreditClass = FilterValue(filterApplied = false, value = ""),
            transactionList = transactionList,
            transactionAdapter = transactionAdapter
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