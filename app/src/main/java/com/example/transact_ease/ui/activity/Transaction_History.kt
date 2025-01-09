package com.example.transact_ease.ui.activity

import android.app.DatePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.ImageView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.reflect.KMutableProperty0

class Transaction_History : AppCompatActivity() {
    // Track selection state for each filter type
    private var hasStatusSelection = false
    private var hasPaymentModeSelection = false
    private var hasAmountSelection = false

    // Store the currently selected menu items
    private var selectedStatusItem: MenuItem? = null
    private var selectedPaymentModeItem: MenuItem? = null
    private var selectedAmountItem :MenuItem ?= null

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
        val paymentModeChip: Chip = findViewById(R.id.paymentModeFilterChip)
        val amountFilterChip : Chip = findViewById(R.id.amountFilterChip)


        // Default values for chips
        val defaultStatusText = "Transaction Status"
        val defaultPaymentModeText = "Transaction Method"
        val defaultAmountText = "Amount"


        // Initialize chips with default text
        statusChip.text = defaultStatusText
        paymentModeChip.text = defaultPaymentModeText
        amountFilterChip.text = defaultAmountText

        // Set up Status Filter
        statusChip.setOnClickListener {
//            showPopupMenu(
//                view = it,
//                menuRes = R.menu.status_filter_menu,
//                defaultText = defaultStatusText,
//                selectionFlag = ::hasStatusSelection,
//                selectedItem = ::selectedStatusItem
//            )

            // BottomSheetDialog
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.transaction_status,null)
            val cancel = view.findViewById<ImageView>(R.id.menuclose_ts)
            cancel.setOnClickListener {
                dialog.dismiss()
            }
            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }

        // Set up Payment Mode Filter
        paymentModeChip.setOnClickListener {
            showPopupMenu(
                view = it,
                menuRes = R.menu.payment_mode_menu,
                defaultText = defaultPaymentModeText,
                selectionFlag = ::hasPaymentModeSelection,
                selectedItem = ::selectedPaymentModeItem
            )
        }

        // Set up Amount Filter
        paymentModeChip.setOnClickListener {
//            showPopupMenu(
//                view = it,
//                menuRes = R.menu.payment_mode_menu,
//                defaultText = defaultPaymentModeText,
//                selectionFlag = ::hasPaymentModeSelection,
//                selectedItem = ::selectedPaymentModeItem
//            )

            // BottomSheetDialog
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.transaction_mode,null)
            val cancel = view.findViewById<ImageView>(R.id.menuclose_tm)
            cancel.setOnClickListener {
                dialog.dismiss()
            }
            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }

        // Find the Date Button
        val dateButton: Button = findViewById(R.id.dateButton)

        // Set default current date on the button
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        dateButton.text = currentDate

        // Set an OnClickListener to open the DatePickerDialog
        dateButton.setOnClickListener {
            // Get the current date
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            // Create a DatePickerDialog
            val datePickerDialog = DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    // Update the button text with the selected date
                    val formattedDate = "${selectedDay}/${selectedMonth + 1}/$selectedYear"
                    dateButton.text = formattedDate
                },
                year,
                month,
                day
            )


            val today = calendar.timeInMillis

            datePickerDialog.datePicker.maxDate = today
            // Show the DatePickerDialog
            datePickerDialog.show()
        }

        amountFilterChip.setOnClickListener {
            val dialog = BottomSheetDialog(this)
            val view = layoutInflater.inflate(R.layout.amount_layout,null)
            val cancel = view.findViewById<ImageView>(R.id.menuclose_amt)
            cancel.setOnClickListener {
                dialog.dismiss()
            }
            dialog.setCancelable(false)
            dialog.setContentView(view)
            dialog.show()
        }
    }

    private fun showPopupMenu(
        view: View,
        menuRes: Int,
        defaultText: String,
        selectionFlag: KMutableProperty0<Boolean>,
        selectedItem: KMutableProperty0<MenuItem?>
    ) {
        val popupMenu = PopupMenu(this, view)
        popupMenu.menuInflater.inflate(menuRes, popupMenu.menu)

        // Restore previous selection state
        selectedItem.get()?.let { prevSelectedItem ->
            // Find and check the previously selected item
            popupMenu.menu.findItem(prevSelectedItem.itemId)?.isChecked = true
        }

        popupMenu.setOnMenuItemClickListener { menuItem ->
            if (view is Chip) {
                if (menuItem.isChecked) {
                    // Toggle off the current item and reset the chip text
                    menuItem.isChecked = false
                    view.text = defaultText
                    selectionFlag.set(false)
                    selectedItem.set(null)
                } else {
                    // Uncheck the previously selected item (if any)
                    selectedItem.get()?.isChecked = false

                    // Set the new selection
                    menuItem.isChecked = true
                    view.text = menuItem.title
                    selectionFlag.set(true)
                    selectedItem.set(menuItem)
                }
            }
            true
        }

        popupMenu.setOnDismissListener {
            // Reset to default if no selection
            if (view is Chip && !selectionFlag.get()) {
                view.text = defaultText
                selectedItem.set(null)
            }
        }

        popupMenu.show()
    }
}