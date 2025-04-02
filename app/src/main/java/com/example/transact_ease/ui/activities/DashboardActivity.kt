package com.example.transact_ease.ui.activities

import AmountRangeFilter
import DateRangeFilter
import FilterList
import FilterValue
import android.app.DatePickerDialog
import android.app.ProgressDialog
import android.content.Intent
import android.graphics.Color
import android.icu.util.Calendar
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.App
import com.example.transact_ease.R
import com.example.transact_ease.utils.TranslationHelper
import com.example.transact_ease.data.model.TransactionSummary.Transaction
import com.example.transact_ease.databinding.ActivityDashboardBinding
import com.example.transact_ease.ui.adapters.TransactionAdapter
import com.example.transact_ease.ui.adapters.TransactionHelper.searchTransaction
import com.example.transact_ease.voidTransactions
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess

class DashboardActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var translationHelper: TranslationHelper
    private lateinit var progressDialog: ProgressDialog
    private var currentLanguage = ""
    private var isFirstTranslation = true
    private var logoutDialogTranslations: LogoutDialogTranslations? = null
    private lateinit var salesAmountTextView: TextView
    private lateinit var totalOrdersTextView: TextView
    private lateinit var pieChartEntries: List<PieEntry>
    private lateinit var transactionAdapter: TransactionAdapter
    private val transactionList = mutableListOf<Transaction>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        progressDialog = ProgressDialog(this).apply {
            setMessage("Downloading translation model...")
            setCancelable(false)
        }

        translationHelper = TranslationHelper()
        currentLanguage = App.getLanguage(this)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupDrawer()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.navigationView.setNavigationItemSelectedListener(this)
        setupSimplePieChart()

        binding.hamburger.setOnClickListener {
            binding.drawerLayout.open()
        }

        setupRecyclerView()

        val dateButton: Button = findViewById(R.id.dateButton)
        val currentDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
        dateButton.text = "Today"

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

        salesAmountTextView = findViewById(R.id.sales_amount)
        totalOrdersTextView = findViewById(R.id.total_orders_count)

        translateUI(currentLanguage)

        // Find the BottomNavigationView
        val bottomNavigationView = findViewById<BottomNavigationView>(R.id.bottom_navigation)
        bottomNavigationView.visibility = View.VISIBLE
        bottomNavigationView.bringToFront()

// Set the item selection listener
        bottomNavigationView.setOnItemSelectedListener { item ->
            when(item.itemId) {
                R.id.newPayment -> {
                    startActivity(Intent(this@DashboardActivity, Category_Selection::class.java))
                    true
                }
                R.id.history -> {
                    startActivity(Intent(this@DashboardActivity, Transaction_History::class.java))
                    true
                }
                R.id.printReceipt -> {
                    startActivity(Intent(this@DashboardActivity, PrintReceipt::class.java))
                    true
                }
                R.id.settings -> {
                    startActivity(Intent(this@DashboardActivity, Settings::class.java))
                    true
                }
                else -> false
            }
        }
    }

    private fun setupDrawer() {
        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            R.string.drawer_open,
            R.string.drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()
    }

    private fun setupRecyclerView() {
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerView)
        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) {transactionId ->
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionId",transactionId)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        // Load all transactions by default
        searchTransaction(
            this,
            customerRefIdClass = FilterValue(filterApplied = false, value = ""),
            transactionIdClass = FilterValue(filterApplied = false, value = ""),
            transactionDateClass = DateRangeFilter(filterApplied = false, fromValue = "2025-01-22T23:36:30.162281", toValue = "2025-02-25T23:36:30.162281"),
            transactionAmountClass = AmountRangeFilter(filterApplied = false, minValue = 0, maxValue = Int.MAX_VALUE),
            transactionStatusClass = FilterValue(filterApplied = false, value = ""),
            paymentModeClass = FilterList(filterApplied = false, values = listOf("IzzyPaySmartCard")),
            debitCreditClass = FilterValue(filterApplied = false, value = ""),
            transactionList = transactionList,  // Pass your list
            transactionAdapter = transactionAdapter // Pass your adapter
        )
    }

    private fun translateUI(targetLanguageCode: String) {
        if (isFirstTranslation) {
            progressDialog.show()
            isFirstTranslation = false
        }

        translationHelper.initializeTranslator("en", targetLanguageCode)

        translateTextView(binding.appTitle, "APOS SmartCard")
        translateTextView(binding.todaySales, "Today's Sales")
        translateTextView(binding.totalOrders, "Total Orders")
//        translateTextView(binding.newPaymentText, "New Payment")
//        translateTextView(binding.historyText, "History")
//        translateTextView(binding.printReceiptText, "Print Receipt")
//        translateTextView(binding.settingsText, "Settings")
        translateTextView(binding.recentTransactionsTitle, "Recent Transactions")

        translateAndLocalizeNumbers(targetLanguageCode)
        //translatePieChartData(targetLanguageCode)

        val menu = binding.navigationView.menu
        translateMenuItem(menu.findItem(R.id.nav_profile), "Profile")
        translateMenuItem(menu.findItem(R.id.nav_resetpassword), "Reset Password")
        translateMenuItem(menu.findItem(R.id.nav_settings), "Settings")
        translateMenuItem(menu.findItem(R.id.nav_ITSupport), "IT Support")
        translateMenuItem(menu.findItem(R.id.nav_voidTransactions), "Void Transactions")
        translateMenuItem(menu.findItem(R.id.nav_FAQs), "FAQs")
        translateMenuItem(menu.findItem(R.id.nav_logout), "Logout")

        translateLogoutDialog()

        progressDialog.dismiss()
    }

    private fun translateTextView(textView: TextView, defaultText: String) {
        translationHelper.translateText(
            defaultText,
            onSuccess = { translatedText ->
                runOnUiThread {
                    textView.text = translatedText
                }
            },
            onFailure = { exception ->
                runOnUiThread {
                    textView.text = defaultText
                    if (!exception.message?.contains("network", ignoreCase = true)!!) {
                        Toast.makeText(
                            this,
                            "Translation failed: ${exception.message}",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    private fun translateMenuItem(menuItem: MenuItem?, defaultText: String) {
        menuItem?.let { item ->
            translationHelper.translateText(
                defaultText,
                onSuccess = { translatedText ->
                    runOnUiThread {
                        item.title = translatedText
                    }
                },
                onFailure = { item.title = defaultText }
            )
        }
    }

    private fun translateAndLocalizeNumbers(targetLanguageCode: String) {
        val salesAmountView = findViewById<TextView>(R.id.sales_amount)
        val totalOrdersView = findViewById<TextView>(R.id.total_orders_count)

        when (targetLanguageCode) {
            "hi" -> {
                val hindiNumerals = mapOf(
                    '0' to '०', '1' to '१', '2' to '२', '3' to '३', '4' to '४',
                    '5' to '५', '6' to '६', '7' to '७', '8' to '८', '9' to '९'
                )

                salesAmountView.text = "5263".map { hindiNumerals[it] ?: it }.joinToString("")
                totalOrdersView.text = "43".map { hindiNumerals[it] ?: it }.joinToString("")
            }
            "mr" -> {
                val marathiNumerals = mapOf(
                    '0' to '०', '1' to '१', '2' to '२', '3' to '३', '4' to '४',
                    '5' to '५', '6' to '६', '7' to '७', '8' to '८', '9' to '९'
                )

                salesAmountView.text = "5263".map { marathiNumerals[it] ?: it }.joinToString("")
                totalOrdersView.text = "43".map { marathiNumerals[it] ?: it }.joinToString("")
            }
            else -> {
                salesAmountView.text = "5263"
                totalOrdersView.text = "43"
            }
        }
    }

//    private fun translatePieChartData(targetLanguageCode: String) {
//
//        val entries = listOf(
//            "IzzyPay Smartcard" to 13f,
//            "IzzyPay QR" to 23f,
//            "Cash" to 27f,
//            "UPI" to 13f,
//            "Payment Gateway" to 10f
//        )
//
//        var translatedCount = 0
//        val translatedEntries = mutableListOf<PieEntry>()
//
//        entries.forEach { (label, value) ->
//            when (targetLanguageCode) {
//                "hi" -> {
//                    val hindiLabels = mapOf(
//                        "IzzyPay Smartcard" to "इज़ीपे स्मार्टकार्ड",
//                        "IzzyPay QR" to "इज़ीपे क्यूआर",
//                        "Cash" to "नकद",
//                        "UPI" to "यूपीआई",
//                        "Payment Gateway" to "पेमेंट गेटवे"
//                    )
//                    val translatedLabel = hindiLabels[label] ?: label
//                    translatedEntries.add(PieEntry(value, translatedLabel))
//                }
//                "mr" -> {
//                    val marathiLabels = mapOf(
//                        "IzzyPay Smartcard" to "इझीपे स्मार्टकार्ड",
//                        "IzzyPay QR" to "इझीपे क्यूआर",
//                        "Cash" to "रोख",
//                        "UPI" to "यूपीआय",
//                        "Payment Gateway" to "पेमेंट गेटवे"
//                    )
//                    val translatedLabel = marathiLabels[label] ?: label
//                    translatedEntries.add(PieEntry(value, translatedLabel))
//                }
//                else -> {
//                    translatedEntries.add(PieEntry(value, label))
//                }
//            }
//            translatedCount++
//
//            if (translatedCount == entries.size) {
//                updatePieChartWithTranslatedData(translatedEntries, targetLanguageCode)
//            }
//        }
//
//        val methodAmountFormat = when (targetLanguageCode) {
//            "hi" -> "विधि: %s\nराशि: %s"
//            "mr" -> "पद्धत: %s\nरक्कम: %s"
//            else -> "Method: %s\nAmount: %s"
//        }
//        binding.methodAmountTextView.tag = methodAmountFormat
//    }

    private fun setupSimplePieChart() {
        val simplePieChart = binding.pieChart

        // Define and store entries
        pieChartEntries = listOf(
            PieEntry(10f, "IzzyPay Smartcard"),
            PieEntry(20f, "IzzyPay QR"),
            PieEntry(30f, "Cash"),
            PieEntry(13f, "UPI"),
            PieEntry(10f, "Payment Gateway")
        ).sortedByDescending { it.value }

        val colorPalette = listOf(
            Color.parseColor("#4d5b84"),
            Color.parseColor("#677aa6"),
            Color.parseColor("#8a9ac1"),
            Color.parseColor("#acb8d5"),
            Color.parseColor("#cfd6e8")
        )

        val dataSet = PieDataSet(pieChartEntries, "Payment Methods").apply {
            colors = colorPalette.take(pieChartEntries.size)
            setDrawValues(true)
            valueTextSize = 12f
            valueTextColor = Color.WHITE
        }

        val data = PieData(dataSet).apply {
            setValueTextSize(12f)
            // Format values as percentages
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    // Calculate actual percentage based on total
                    val total = pieChartEntries.sumOf { it.value.toDouble() }
                    val percentage = (value / total.toFloat()) * 100
                    return String.format("%.1f%%", percentage)
                }
            })
        }

        with(simplePieChart) {
            this.data = data
            description.isEnabled = false
            isRotationEnabled = false
            isDrawHoleEnabled = false
            setDrawEntryLabels(false)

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

            setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: Entry?, h: Highlight?) {
                    if (e is PieEntry) {
                        val method = e.label
                        val amount = e.value
                        val total = pieChartEntries.sumOf { it.value.toDouble() }
                        val percentage = (amount / total.toFloat()) * 100
                        binding.methodAmountTextView.text = "Method: $method\nAmount: $amount (${String.format("%.1f%%", percentage)})"
                    }
                }

                override fun onNothingSelected() {
                    binding.methodAmountTextView.text = ""
                }
            })
        }
    }

//    private fun updatePieChartWithTranslatedData(entries: List<PieEntry>, targetLanguageCode: String) {
//        val colorPalette = listOf(
//            Color.parseColor("#4d5b84"),
//            Color.parseColor("#677aa6"),
//            Color.parseColor("#8a9ac1"),
//            Color.parseColor("#acb8d5"),
//            Color.parseColor("#cfd6e8")
//        )
//
//        val dataSet = PieDataSet(entries, "").apply {
//            colors = colorPalette.take(entries.size)
//            setDrawValues(true)
//            valueTextSize = 12f
//            valueTextColor = Color.WHITE
//
//            valueFormatter = object : ValueFormatter() {
//                override fun getFormattedValue(value: Float): String {
//                    return when (targetLanguageCode) {
//                        "hi" -> value.toString().map {
//                            if (it.isDigit()) {
//                                mapOf('0' to '०', '1' to '१', '2' to '२', '3' to '३', '4' to '४',
//                                    '5' to '५', '6' to '६', '7' to '७', '8' to '८', '9' to '९')[it] ?: it
//                            } else it
//                        }.joinToString("") + "%"
//                        "mr" -> value.toString().map {
//                            if (it.isDigit()) {
//                                mapOf('0' to '०', '1' to '१', '2' to '२', '3' to '३', '4' to '४',
//                                    '5' to '५', '6' to '६', '7' to '७', '8' to '८', '9' to '९')[it] ?: it
//                            } else it
//                        }.joinToString("") + "%"
//                        else -> "${value}%"
//                    }
//                }
//            }
//        }
//
//        val data = PieData(dataSet)
//        binding.pieChart.apply {
//            this.data = data
//            description.isEnabled = false
//            legend.apply {
//                textSize = 12f
//                when (targetLanguageCode) {
//                    "hi", "mr" -> {
//                        xOffset = if (resources.configuration.layoutDirection == View.LAYOUT_DIRECTION_RTL) -10f else 10f
//                    }
//                }
//            }
//            invalidate()
//        }
//    }

    private fun translateLogoutDialog() {
        try {
            translationHelper.translateText(
                "Logout",
                onSuccess = { translatedTitle ->
                    translationHelper.translateText(
                        "Are you sure you want to logout?",
                        onSuccess = { translatedMessage ->
                            translationHelper.translateText(
                                "Yes",
                                onSuccess = { translatedYes ->
                                    translationHelper.translateText(
                                        "No",
                                        onSuccess = { translatedNo ->
                                            logoutDialogTranslations = LogoutDialogTranslations(
                                                title = translatedTitle,
                                                message = translatedMessage,
                                                yes = translatedYes,
                                                no = translatedNo
                                            )
                                        },
                                        onFailure = {
                                            logoutDialogTranslations = LogoutDialogTranslations(
                                                title = translatedTitle,
                                                message = translatedMessage,
                                                yes = translatedYes,
                                                no = "No"
                                            )
                                        }
                                    )
                                },
                                onFailure = {
                                    logoutDialogTranslations = LogoutDialogTranslations(
                                        title = translatedTitle,
                                        message = translatedMessage,
                                        yes = "Yes",
                                        no = "No"
                                    )
                                }
                            )
                        },
                        onFailure = {
                            logoutDialogTranslations = LogoutDialogTranslations(
                                title = translatedTitle,
                                message = "Are you sure you want to logout?",
                                yes = "Yes",
                                no = "No"
                            )
                        }
                    )
                },
                onFailure = {
                    logoutDialogTranslations = LogoutDialogTranslations(
                        title = "Logout",
                        message = "Are you sure you want to logout?",
                        yes = "Yes",
                        no = "No"
                    )
                }
            )
        } catch (e: Exception) {
            logoutDialogTranslations = LogoutDialogTranslations(
                title = "Logout",
                message = "Are you sure you want to logout?",
                yes = "Yes",
                no = "No"
            )
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_profile -> startActivity(Intent(this, ViewProfile::class.java))
            R.id.nav_resetpassword -> startActivity(Intent(this, ResetPassword::class.java))
            R.id.nav_settings -> {
                startActivity(Intent(this, Settings::class.java))
                //Toast.makeText(this, "Settings Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_ITSupport -> Toast.makeText(this, "IT Support Clicked", Toast.LENGTH_SHORT).show()
            R.id.nav_voidTransactions -> {
                startActivity(Intent(this, voidTransactions::class.java))
                //Toast.makeText(this, "Void Transactions Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_FAQs -> {
                startActivity(Intent(this, FAQActivity::class.java))
                //Toast.makeText(this, "FAQs Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_logout -> showLogoutDialog()
        }
        binding.drawerLayout.closeDrawers()
        return true
    }

    private fun showLogoutDialog() {
        val translations = logoutDialogTranslations
        AlertDialog.Builder(this)
            .setTitle(translations?.title ?: "Logout")
            .setMessage(translations?.message ?: "Are you sure you want to logout?")
            .setPositiveButton(translations?.yes ?: "Yes") { _, _ ->
                getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply()
                Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(this)
                }
                Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(translations?.no ?: "No") { dialog, _ -> dialog.dismiss() }
            .create()
            .show()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (toggle.onOptionsItemSelected(item)) {
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        AlertDialog.Builder(this)
            .setTitle("Exit")
            .setMessage("Are you sure you want to exit?")
            .setPositiveButton("Yes") { dialog, _ ->
                dialog.dismiss()
                super.onBackPressed()
                finishAffinity()
                exitProcess(0)
            }
            .setNegativeButton("No") { dialog, _ -> dialog.dismiss() }
            .create()
            .show()
    }

//    // Click handlers for menu items
//    fun onNewPaymentOptionClicked(view: View) {
//        startActivity(Intent(this@DashboardActivity, Category_Selection::class.java))
//    }
//
//    fun onHistoryClicked(view: View) {
//        startActivity(Intent(this@DashboardActivity, Transaction_History::class.java))
//    }
//
//    fun onSettingsClicked(view: View) {
//        startActivity(Intent(this@DashboardActivity, Settings::class.java))
//    }
//
//    fun onPrintReceiptClicked(view: View) {
//        startActivity(Intent(this@DashboardActivity, PrintRecipt::class.java))
//    }

    override fun onDestroy() {
        super.onDestroy()
        if (progressDialog.isShowing) {
            progressDialog.dismiss()
        }
        translationHelper.close()
    }

    private data class LogoutDialogTranslations(
        val title: String,
        val message: String,
        val yes: String,
        val no: String
    )
}