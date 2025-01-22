package com.example.transact_ease.ui.activity

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.databinding.ActivityDashboardBinding
import com.example.transact_ease.voidTransactions
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.android.material.navigation.NavigationView
import java.util.Map
import kotlin.system.exitProcess

class DashboardActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var toggle: ActionBarDrawerToggle

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize View Binding
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set edge-to-edge padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set up the ActionBarDrawerToggle for the navigation drawer
        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            R.string.drawer_open,
            R.string.drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Enable hamburger menu
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Set up navigation menu item click listener
        binding.navigationView.setNavigationItemSelectedListener(this)

        // Initialize and set up PieChart (No need to use findViewById here)
        setupSimplePieChart()

        // Hamburger menu icon click listener
        binding.hamburger.setOnClickListener {
            binding.drawerLayout.open()
        }

        // Find the RecyclerView in the layout
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)

// Set the LayoutManager
        recyclerView.layoutManager = LinearLayoutManager(this)

// Prepare the list of transactions
        val transactions = listOf(
            Transaction("Payment #1233", "Card Payment", "Today, 2:30 PM", 45.50, R.drawable.correct),
            Transaction("Payment #1234", "UPI Payment", "Yesterday, 1:00 PM", 120.00, R.drawable.correct)
        )

// Set the adapter with a click listener
        recyclerView.adapter = TransactionAdapter(transactions) { transaction ->
            // Navigate to the viewReceipt activity
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionNumber", transaction.number)
            intent.putExtra("transactionType", transaction.type)
            intent.putExtra("transactionTime", transaction.time)
            intent.putExtra("transactionAmount", transaction.amount)
            startActivity(intent)
        }
    }
    private fun setupSimplePieChart() {
        // Use the PieChart from ViewBinding
        val simplePieChart = binding.pieChart // Accessing PieChart using View Binding

        val entries = arrayListOf(
            PieEntry(13f, "IzzyPay Smartcard"),
            PieEntry(23f, "IzzyPay QR"),
            PieEntry(17f, "Cash"),
            PieEntry(13f, "UPI"),
            PieEntry(10f, "Payment Gateway")
        )

        val sortedEntries = entries.sortedByDescending { it.value }

        val colorPalette = listOf(
            Color.parseColor("#4d5b84"),
            Color.parseColor("#677aa6"),
            Color.parseColor("#8a9ac1"),
            Color.parseColor("#acb8d5"),
            Color.parseColor("#cfd6e8")
        )

        val entryColors = sortedEntries.mapIndexed { index, _ ->
            colorPalette.getOrElse(index) { colorPalette.last() }
        }

        val dataSet = PieDataSet(sortedEntries, "Payment Methods").apply {
            colors = entryColors
            setDrawValues(false)
        }

        val data = PieData(dataSet).apply {
            setValueTextSize(0f)  // Ensure that no text is displayed for values
        }

        // Set PieChart data and properties
        with(simplePieChart) {
            this.data = data
            description.isEnabled = false
            isRotationEnabled = false
            isDrawHoleEnabled = false  // Disable hole in the center
            setDrawEntryLabels(false)  // Remove labels from pie sections

            // Legend configuration
            legend.apply {
                isEnabled = true
                textSize = 12f
                orientation = Legend.LegendOrientation.VERTICAL
                verticalAlignment = Legend.LegendVerticalAlignment.CENTER
                horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
                setDrawInside(false)
                xOffset = 10f
                yOffset = 0f
                form = Legend.LegendForm.CIRCLE
            }

            animateXY(1500, 1500)

            // Set the listener to handle value selection
            setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: Entry?, h: Highlight?) {
                    if (e is PieEntry) {
                        val method = e.label
                        val amount = e.value
                        binding.methodAmountTextView.text = "Method: $method\nAmount: $amount"
                    }
                }

                override fun onNothingSelected() {
                    // Reset the TextView when nothing is selected
                    binding.methodAmountTextView.text = "Method: \nAmount: "
                }
            })
        }
    }


    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle.onOptionsItemSelected(item)) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_profile -> {
                startActivity(Intent(this, ViewProfile::class.java))
            }
            R.id.nav_resetpassword -> {
                startActivity(Intent(this, ConfirmNewPassword::class.java))
            }
            R.id.nav_settings -> {
                startActivity(Intent(this, Settings::class.java))
                Toast.makeText(this, "Settings Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_ITSupport -> {
                Toast.makeText(this, "IT Support Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_voidTransactions -> {
                startActivity(Intent(this, voidTransactions::class.java))
                Toast.makeText(this, "Void Transactions Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_FAQs -> {
                startActivity(Intent(this, FAQActivity::class.java))
                Toast.makeText(this, "FAQs Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_logout -> {
                AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes") { _, _ ->
                        // Clear session data
                        getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply()

                        // Redirect to the login screen
                        Intent(this, LoginActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                            startActivity(this)
                        }
                        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
                    .create()
                    .show()
            }
        }
        binding.drawerLayout.closeDrawers()
        return true
    }

    @Deprecated("This method has been deprecated in favor of using the\n      {@link OnBackPressedDispatcher} via {@link #getOnBackPressedDispatcher()}.")
    override fun onBackPressed() {
        // Create an AlertDialog builder
        val builder = AlertDialog.Builder(this)
        builder.setTitle("Exit")
        builder.setMessage("Are you sure you want to exit?")

        // Set positive button (Yes)
        builder.setPositiveButton("Yes") { dialog, _ ->
            dialog.dismiss()
            super.onBackPressed() // Exit the activity
            finishAffinity() // This will close all activities and exit the app
            exitProcess(0)
        }

        // Set negative button (No)
        builder.setNegativeButton("No") { dialog, _ ->
            dialog.dismiss() // Dismiss the dialog
        }
        // Show the dialog
        builder.create().show()
    }

    fun onNewPaymentOptionClicked(view: View) {
        startActivity(Intent(this@DashboardActivity, Category_Selection::class.java))
    }

    fun onHistoryClicked(view: View) {
        startActivity(Intent(this@DashboardActivity, Transaction_History::class.java))
    }
    fun onSettingsClicked(view: View) {
        startActivity(Intent(this@DashboardActivity, Settings::class.java))
    }
    fun onPrintReceiptClicked(view: View){
        startActivity(Intent(this@DashboardActivity, PrintRecipt::class.java))
    }

}
