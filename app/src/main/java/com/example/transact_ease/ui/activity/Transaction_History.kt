package com.example.transact_ease.ui.activity

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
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
import com.example.transact_ease.data.Search_Transaction.Headers
import com.example.transact_ease.data.Search_Transaction.RequestDetails
import com.example.transact_ease.data.Search_Transaction.TransactionRequest
import com.example.transact_ease.data.Search_Transaction.TransactionResponse
import com.example.transact_ease.data.model.Transaction
import com.example.transact_ease.network.RetrofitClient
import com.example.transact_ease.ui.adapter.TransactionAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.search.SearchBar
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class Transaction_History : AppCompatActivity() {
    // Track selection state for each filter type
    private var hasStatusSelection = false
    private var hasPaymentModeSelection = false
    private var hasAmountSelection = false
    private val transactionList = mutableListOf<Transaction>()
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

        // Default values for chips
        val defaultStatusText = "Status"
        val defaultPaymentModeText = "Transaction Method"
        val defaultAmountText = "Amount"

        // Initialize chips with default text
        statusChip.text = defaultStatusText
        TransactionMode.text = defaultPaymentModeText
        amountFilterChip.text = defaultAmountText

        // Set up Status Filter

        // Store selected status values
        val selectedStatusFilters = mutableSetOf<String>()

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

            // Restore previously selected filters
            checkBoxes.forEach { checkBox ->
                checkBox?.isChecked = selectedStatusFilters.contains(checkBox.text.toString())
            }

            cancel.setOnClickListener { dialog.dismiss() }
            cancelTs.setOnClickListener {
                checkBoxes.forEach { it?.isChecked = false }
                selectedStatusFilters.clear()
                hasStatusSelection = false
                statusChip.text = defaultStatusText
                statusChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                statusChip.chipStrokeWidth = 0f
                statusChip.setChipStrokeColorResource(android.R.color.transparent)
                dialog.dismiss()
            }
            applyTs.setOnClickListener {
                selectedStatusFilters.clear()
                checkBoxes.forEach { checkBox ->
                    if (checkBox?.isChecked == true) {
                        selectedStatusFilters.add(checkBox.text.toString())
                    }
                }
                hasStatusSelection = selectedStatusFilters.isNotEmpty()
                statusChip.text = if (hasStatusSelection) "Status Selected" else defaultStatusText

                // Change color if a filter is selected
                if (hasStatusSelection) {
                    statusChip.setChipBackgroundColorResource(R.color.selected_chip_bg)
                    statusChip.chipStrokeWidth = resources.getDimension(R.dimen.chip_stroke_width) // typically 1-2dp
                    statusChip.setChipStrokeColorResource(R.color.chip_stroke_color)
                } else {
                    statusChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                    statusChip.chipStrokeWidth = 0f
                    statusChip.setChipStrokeColorResource(android.R.color.transparent)
                }

                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }


        // Set up Payment Mode Filter
        // Store selected Payment Mode
        var selectedPaymentMode: String? = null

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


            // Restore previous selection
            checkBoxes.forEach { checkBox ->
                checkBox?.isChecked = checkBox?.text.toString() == selectedPaymentMode
            }

            cancel.setOnClickListener { dialog.dismiss() }
            cancelTm.setOnClickListener {
                selectedPaymentMode = null
                hasPaymentModeSelection = false
                TransactionMode.text = defaultPaymentModeText
                TransactionMode.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }
            applyTm.setOnClickListener {
                selectedPaymentMode = checkBoxes.find { it?.isChecked == true }?.text.toString()
                hasPaymentModeSelection = selectedPaymentMode != null
                TransactionMode.text = if (hasPaymentModeSelection) "Payment Method Selected" else defaultPaymentModeText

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
        // Store selected amount range
        var selectedAmountRange: String? = null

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

            cancel.setOnClickListener { dialog.dismiss() }
            cancelAm.setOnClickListener {
                selectedAmountRange = null
                hasAmountSelection = false
                amountFilterChip.text = defaultAmountText
                amountFilterChip.setChipBackgroundColorResource(R.color.default_chip_bg)
                dialog.dismiss()
            }
            applyAm.setOnClickListener {
                selectedAmountRange = checkBoxes.find { it?.isChecked == true }?.text.toString()
                hasAmountSelection = selectedAmountRange != null
                amountFilterChip.text = if (hasAmountSelection) "Amount Selected" else defaultAmountText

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


        // Date Picker
        val dateButton: Button = findViewById(R.id.dateButton)
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        dateButton.text = currentDate

        dateButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, day ->
                    dateButton.text = "${day}/${month + 1}/$year"
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.maxDate = calendar.timeInMillis
            datePickerDialog.show()
        }

        val backarr=findViewById<ImageView>(R.id.backarrow)
        backarr.setOnClickListener {
            startActivity(Intent(this@Transaction_History,DashboardActivity::class.java))
            finish()
        }

        // 1. Find the RecyclerView in the layout
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

        // 2. Set the LayoutManager
        recyclerView.layoutManager = LinearLayoutManager(this)

        // 3. Prepare the list of transactions
//        val transactions = listOf(
//            Transaction("Payment #1233", "Card Payment", "Today, 2:30 PM", 45.50, R.drawable.correct),
//            Transaction("Payment #1234", "UPI Payment", "Yesterday, 1:00 PM", 120.00, R.drawable.correct)
//        )
        transactionAdapter = TransactionAdapter(transactionList) {transaction->
            val intent = Intent(this, viewReceipt::class.java)

            intent.putExtra("uid", transaction.uid)
            intent.putExtra("tid", transaction.tid)
            intent.putExtra("mid", transaction.mid)
            intent.putExtra("transactionNumber", transaction.number)
            intent.putExtra("transactionType", transaction.type)
            intent.putExtra("transactionTime", transaction.time)
            intent.putExtra("transactionAmount", transaction.amount)
            startActivity(intent)
        }
        // 4. Attach the adapter to the RecyclerView
        recyclerView.adapter = transactionAdapter

        // Search Transaction
        val searchBar: EditText
        val hitsearch:ImageView
        searchBar = findViewById(R.id.searchbar)
        hitsearch = findViewById(R.id.hitsearch)


        // Trigger API when the user clicks the search icon
        hitsearch.setOnClickListener {
            val transactionId = searchBar.text.toString().trim()
            if (transactionId.isNotEmpty()) {
                searchTransaction(transactionId)
            } else {
                Toast.makeText(this, "Enter Transaction ID", Toast.LENGTH_SHORT).show()
            }
            true
        }
    }

    private fun searchTransaction(transactionId: String) {
        val sharedPreferences = getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        val token = sharedPreferences.getString("JWT_TOKEN", null)
        if (token.isNullOrEmpty()) {
            Toast.makeText(this, "User not authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val request = TransactionRequest(
            headers = Headers(),
            requestDetails = RequestDetails(filterValue = transactionId)
        )

        val call = RetrofitClient.instance.getTransactionHistory("Bearer $token", request)
        call.enqueue(object : Callback<TransactionResponse> {
            override fun onResponse(call: Call<TransactionResponse>, response: Response<TransactionResponse>) {
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.responseCode == "0") {
                            val transactions = it.responseData.map { transaction ->
                                Transaction(
                                    number = transaction.transactionId,
                                    type = transaction.transactionMode ?: "Unknown",
                                    time = transaction.transactionDate ?: "N/A",
                                    amount = transaction.transactionAmount ?: 0.0,
                                    uid = transaction.uid,
                                    mid = transaction.mid,
                                    tid = transaction.tid,
                                    rrn = transaction.rrn,
                                    checkIcon = R.drawable.correct
                                )
                            }

                            // Update RecyclerView Data
                            transactionList.clear()
                            transactionList.addAll(transactions)
                            transactionAdapter.notifyDataSetChanged()

                            Toast.makeText(applicationContext, "Transactions Loaded", Toast.LENGTH_LONG).show()
                        } else {
                            Toast.makeText(applicationContext, "Error: ${it.responseDesc}", Toast.LENGTH_LONG).show()
                        }
                    }
                } else {
                    Toast.makeText(applicationContext, "API Error: ${response.code()}", Toast.LENGTH_LONG).show()
                }
            }

            override fun onFailure(call: Call<TransactionResponse>, t: Throwable) {
                Toast.makeText(applicationContext, "Network Error: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }

}
