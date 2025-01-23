package com.example.transact_ease.ui.activity

import android.app.DatePickerDialog
import android.content.Intent
import android.icu.util.Calendar
import android.os.Bundle
import android.view.MenuItem
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Transaction
import com.example.transact_ease.ui.adapter.TransactionAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class Transaction_History : AppCompatActivity() {
    // Track selection state for each filter type
    private var hasStatusSelection = false
    private var hasPaymentModeSelection = false
    private var hasAmountSelection = false

    // Store the currently selected menu items
    private var selectedStatusItem: MenuItem? = null
    private var selectedPaymentModeItem: MenuItem? = null
    private var selectedAmountItem: MenuItem? = null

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

            cancel.setOnClickListener { dialog.dismiss() }
            cancelTs.setOnClickListener {
                checkBoxes.forEach { it?.isChecked = false }
                hasStatusSelection = false
                selectedStatusItem = null
                statusChip.text = defaultStatusText
                dialog.dismiss()
            }
            applyTs.setOnClickListener {
                hasStatusSelection = checkBoxes.any { it?.isChecked == true }
                statusChip.text = if (hasStatusSelection) "Status Selected" else defaultStatusText

                if (hasStatusSelection) {
                    statusChip.setChipBackgroundColorResource(R.color.button_bg)

                }
                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }

        // Set up Payment Mode Filter
        TransactionMode.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.transaction_mode, null)
            val cancel = view.findViewById<ImageView>(R.id.menuclose_tm)
            val cancelTm = view.findViewById<Button>(R.id.cancel_tm)
            val applyTm = view.findViewById<Button>(R.id.apply_tm)

            cancel.setOnClickListener { dialog.dismiss() }
            cancelTm.setOnClickListener {
                hasPaymentModeSelection = false
                selectedPaymentModeItem = null
                TransactionMode.text = defaultPaymentModeText
                dialog.dismiss()
            }
            applyTm.setOnClickListener {
                hasPaymentModeSelection = true
                TransactionMode.text = "Payment Method Selected"

                TransactionMode.setChipBackgroundColorResource(R.color.button_bg)
                dialog.dismiss()
            }

            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }

        // Set up Amount Filter
        amountFilterChip.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.amount_layout, null)
            val cancel = view.findViewById<ImageView>(R.id.menuclose_amt)

            val cancelAm = view.findViewById<Button>(R.id.cancel_Am)
            val applyAm = view.findViewById<Button>(R.id.apply_Am)

            cancel.setOnClickListener { dialog.dismiss() }
            cancelAm.setOnClickListener {
                hasAmountSelection = false
                selectedAmountItem = null
                amountFilterChip.text = defaultAmountText
                dialog.dismiss()
            }
            applyAm.setOnClickListener {
                hasAmountSelection = true
                amountFilterChip.text = "Amount Selected"
                amountFilterChip.setChipBackgroundColorResource(R.color.button_bg)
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
        val transactions = listOf(
            Transaction("Payment #1233", "Card Payment", "Today, 2:30 PM", 45.50, R.drawable.correct),
            Transaction("Payment #1234", "UPI Payment", "Yesterday, 1:00 PM", 120.00, R.drawable.correct)
        )

        // 4. Attach the adapter to the RecyclerView
        recyclerView.adapter = TransactionAdapter(transactions) {
            // Leave it empty or remove this part completely
        }
    }
}
