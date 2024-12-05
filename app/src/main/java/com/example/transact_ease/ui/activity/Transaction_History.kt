package com.example.transact_ease.ui.activity

import android.app.DatePickerDialog
import android.icu.util.Calendar
import android.os.Bundle
import android.view.MenuInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.Spinner
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.google.android.material.chip.Chip

class Transaction_History : AppCompatActivity() {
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

        // Default values for chips
        val defaultStatusText = "Status"
        val defaultPaymentModeText = "Payment Mode"

        // Set up Status Filter
        statusChip.setOnClickListener {
            showPopupMenu(it, R.menu.status_filter_menu, defaultStatusText)
        }

        // Set up Payment Mode Filter
        paymentModeChip.setOnClickListener {
            showPopupMenu(it, R.menu.payment_mode_menu, defaultPaymentModeText)
        }

        // Find the Date Button
        val dateButton: Button = findViewById(R.id.dateButton)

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

            // Show the DatePickerDialog
            datePickerDialog.show()
        }
    }

    private fun showPopupMenu(view: View, menuRes: Int, defaultText: String) {
        val popupMenu = PopupMenu(this, view)
        popupMenu.menuInflater.inflate(menuRes, popupMenu.menu)

        // Attach a listener to detect selection/deselection
        popupMenu.setOnMenuItemClickListener { menuItem ->
            if (view is Chip) {
                if (menuItem.isChecked) {
                    // Toggle off the current item and reset the chip text
                    menuItem.isChecked = false
                    view.text = defaultText
                } else {
                    // Ensure all items are unchecked before selecting the new one
                    for (i in 0 until popupMenu.menu.size()) {
                        popupMenu.menu.getItem(i).isChecked = false
                    }
                    // Set the new selection
                    menuItem.isChecked = true
                    view.text = menuItem.title
                }
            }
            true
        }

        // Show the popup menu
        popupMenu.setOnDismissListener {
            // Reset chip to default if no items are checked
            if (view is Chip) {
                val noSelection = (0 until popupMenu.menu.size()).none { popupMenu.menu.getItem(it).isChecked }
                if (noSelection) {
                    view.text = defaultText
                }
            }
        }

        popupMenu.show()
    }
}