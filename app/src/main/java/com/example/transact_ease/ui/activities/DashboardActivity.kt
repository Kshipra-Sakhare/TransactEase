package com.example.transact_ease.ui.activities

import AmountRangeFilter
import DateRangeFilter
import FilterList
import FilterValue
import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.*
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.transact_ease.R
import com.example.transact_ease.data.model.TransactionSummary.Transaction
import com.example.transact_ease.databinding.ActivityDashboardBinding
import com.example.transact_ease.ui.adapters.TransactionAdapter
import com.example.transact_ease.utils.TransactionHelper.searchTransaction
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.voidTransactions
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.android.material.navigation.NavigationView
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlin.system.exitProcess
import androidx.core.view.isVisible
import com.github.mikephil.charting.charts.PieChart
import com.google.android.material.bottomsheet.BottomSheetDialog

class DashboardActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var salesAmountTextView: TextView
    private lateinit var totalOrdersTextView: TextView
    private lateinit var pieChartEntries: List<PieEntry>
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var bottomSheetDialog: BottomSheetDialog

    private val transactionList = mutableListOf<Transaction>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupDrawer()
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.navigationView.setNavigationItemSelectedListener(this)
        initBottomSheetDialog()

        binding.hamburger.setOnClickListener {
            binding.drawerLayout.open()
        }

        binding.viewAnalytics.setOnClickListener {
            bottomSheetDialog.show()
        }

        setupRecyclerView()

        salesAmountTextView = binding.salesAmount
        totalOrdersTextView = binding.totalOrdersCount

        // Find the BottomNavigationView
        val bottomNavigationView = binding.bottomNavigation
        bottomNavigationView.visibility = View.VISIBLE
        bottomNavigationView.bringToFront()

        // Set the item selection listener
        bottomNavigationView.setOnItemSelectedListener { item ->
            when (item.itemId) {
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

        // Update UI texts with translations
        updateUITexts()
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
        val recyclerView = binding.recyclerView

        recyclerView.layoutManager = LinearLayoutManager(this)
        transactionAdapter = TransactionAdapter(transactionList) { transactionId ->
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionId", transactionId)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        // Load all transactions by default
        loadDefaultTransactions()
        if(transactionList.isEmpty()){
            binding.recentTransactionsTitle.text ="Recent Transactions \n\n No Recent Transactions....."
        }
    }

    private fun loadDefaultTransactions() {
        val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

        // From: Today at 00:00
        val fromDateTime = LocalDateTime.now().with(LocalTime.MIDNIGHT).format(formatter)

        // To: Current time
        val toDateTime = LocalDateTime.now().format(formatter)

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

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_profile -> startActivity(Intent(this, ViewProfile::class.java))
            R.id.nav_resetpassword -> startActivity(Intent(this, ResetPassword::class.java))
            R.id.nav_settings -> startActivity(Intent(this, Settings::class.java))
            R.id.nav_ITSupport -> Toast.makeText(this, LanguageUtils.getString(this, "dashboard.it_support"), Toast.LENGTH_SHORT).show()
            R.id.nav_voidTransactions -> startActivity(Intent(this, voidTransactions::class.java))
            R.id.nav_FAQs -> startActivity(Intent(this, FAQActivity::class.java))
            R.id.nav_logout -> showLogoutDialog()
        }
        binding.drawerLayout.closeDrawers()
        return true
    }

    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle(LanguageUtils.getString(this, "dashboard.logout_title"))
            .setMessage(LanguageUtils.getString(this, "dashboard.logout_message"))
            .setPositiveButton(LanguageUtils.getString(this, "dashboard.yes")) { _, _ ->
                getSharedPreferences("UserSession", MODE_PRIVATE).edit().clear().apply()
                Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(this)
                }
                Toast.makeText(this, LanguageUtils.getString(this, "dashboard.logout_success"), Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton(LanguageUtils.getString(this, "dashboard.no")) { dialog, _ -> dialog.dismiss() }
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
            .setTitle(LanguageUtils.getString(this, "dashboard.exit_title"))
            .setMessage(LanguageUtils.getString(this, "dashboard.exit_message"))
            .setPositiveButton(LanguageUtils.getString(this, "dashboard.yes")) { dialog, _ ->
                dialog.dismiss()
                super.onBackPressed()
                finishAffinity()
                exitProcess(0)
            }
            .setNegativeButton(LanguageUtils.getString(this, "dashboard.no")) { dialog, _ -> dialog.dismiss() }
            .create()
            .show()
    }

    private fun initBottomSheetDialog() {
        bottomSheetDialog = BottomSheetDialog(this)
        val view = layoutInflater.inflate(R.layout.analytics_bottom_sheet, null)
        bottomSheetDialog.setContentView(view)

        // Set up the pie chart in the bottom sheet
        val pieChart = view.findViewById<PieChart>(R.id.bottomSheetPieChart)
        val methodAmountTextView = view.findViewById<TextView>(R.id.bottomSheetMethodAmountTextView)

        val dateButton = view.findViewById<Button>(R.id.analyticsDateButton)
        dateButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, day ->
                    // Update button text with selected date
                    dateButton.text = "${day}/${month + 1}/$year"

                    // Here you would update the pie chart data based on the selected date
                    // This is where you'd add your logic to load data for the specific date
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            datePickerDialog.datePicker.maxDate = calendar.timeInMillis
            datePickerDialog.show()
        }

        setupPieChartInBottomSheet(pieChart, methodAmountTextView)
    }

    // Modified pie chart setup method for the bottom sheet
    private fun setupPieChartInBottomSheet(pieChart: PieChart, methodAmountTextView: TextView) {
        // Create a map of payment method keys to their localized names
        val paymentMethodNames = mapOf(
            "payment_method.izzy_smartcard" to "IzzyPay Smartcard",
            "payment_method.izzy_qr" to "IzzyPay QR",
            "payment_method.cash" to "Cash",
            "payment_method.upi" to "UPI",
            "payment_method.payment_gateway" to "Payment Gateway"
        )

        // Define and store entries with localized names
        pieChartEntries = listOf(
            PieEntry(10f, LanguageUtils.getString(this, "payment_method.izzy_smartcard")),
            PieEntry(20f, LanguageUtils.getString(this, "payment_method.izzy_qr")),
            PieEntry(30f, LanguageUtils.getString(this, "payment_method.cash")),
            PieEntry(13f, LanguageUtils.getString(this, "payment_method.upi")),
            PieEntry(10f, LanguageUtils.getString(this, "payment_method.payment_gateway"))
        ).sortedByDescending { it.value }

        val colorPalette = listOf(
            Color.parseColor("#4d5b84"),
            Color.parseColor("#677aa6"),
            Color.parseColor("#8a9ac1"),
            Color.parseColor("#acb8d5"),
            Color.parseColor("#cfd6e8")
        )

        val dataSet = PieDataSet(pieChartEntries, "").apply {
            colors = colorPalette.take(pieChartEntries.size)
            setDrawValues(true)
            valueTextSize = 12f
            valueTextColor = Color.WHITE
        }

        // Get current locale for number formatting
        val currentLocale = Locale(LanguageUtils.getCurrentLanguage())
        val numberFormat = NumberFormat.getNumberInstance(currentLocale)

        val data = PieData(dataSet).apply {
            setValueTextSize(12f)
            // Format values as percentages with locale-specific formatting
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val total = pieChartEntries.sumOf { it.value.toDouble() }
                    val percentage = (value / total.toFloat()) * 100
                    return numberFormat.format(percentage) + "%"
                }
            })
        }

        with(pieChart) {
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

            // Update the onValueSelected listener to use localized text
            setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: Entry?, h: Highlight?) {
                    if (e is PieEntry) {
                        val method = e.label
                        val amount = e.value
                        val total = pieChartEntries.sumOf { it.value.toDouble() }
                        val percentage = (amount / total.toFloat()) * 100

                        methodAmountTextView.text = "${
                            LanguageUtils.getString(
                                this@DashboardActivity,
                                "dashboard.method"
                            )
                        }: $method\n" +
                                "${
                                    LanguageUtils.getString(
                                        this@DashboardActivity,
                                        "dashboard.amount"
                                    )
                                }: ${numberFormat.format(amount)} (${numberFormat.format(percentage)}%)"
                    }
                }

                override fun onNothingSelected() {
                    methodAmountTextView.text = ""
                }
            })
        }
    }

    private fun updateUITexts() {
        // Update top bar
        binding.appTitle.text = LanguageUtils.getString(this, "dashboard.app_title")

        // Update horizontal bar
        binding.salesAmountLabel.text = LanguageUtils.getString(this, "dashboard.sales_amount_label")
        binding.totalOrdersLabel.text = LanguageUtils.getString(this, "dashboard.total_orders_label")

        // Get current locale based on the selected language
        val currentLocale = Locale(LanguageUtils.getCurrentLanguage())

        // Format numbers according to locale for sales amount and total orders
        val salesAmountValue = 5263 // Replace with your actual sales amount value
        val totalOrdersValue = 42 // Replace with your actual total orders value

        val numberFormat = NumberFormat.getNumberInstance(currentLocale)

        // Use manual formatting for currency instead of currencyFormat
        binding.salesAmount.text = "${numberFormat.format(salesAmountValue)}"
        binding.totalOrdersCount.text = numberFormat.format(totalOrdersValue)

        // Update recent transactions title
        binding.recentTransactionsTitle.text = LanguageUtils.getString(this, "dashboard.recent_transactions")

        // Update navigation drawer menu items
        binding.navigationView.menu.findItem(R.id.nav_profile)?.title = LanguageUtils.getString(this, "dashboard.profile")
        binding.navigationView.menu.findItem(R.id.nav_resetpassword)?.title = LanguageUtils.getString(this, "dashboard.reset_password")
        binding.navigationView.menu.findItem(R.id.nav_settings)?.title = LanguageUtils.getString(this, "dashboard.settings")
        binding.navigationView.menu.findItem(R.id.nav_ITSupport)?.title = LanguageUtils.getString(this, "dashboard.it_support")
        binding.navigationView.menu.findItem(R.id.nav_voidTransactions)?.title = LanguageUtils.getString(this, "dashboard.void_transactions")
        binding.navigationView.menu.findItem(R.id.nav_FAQs)?.title = LanguageUtils.getString(this, "dashboard.faqs")
        binding.navigationView.menu.findItem(R.id.nav_about)?.title = LanguageUtils.getString(this, "dashboard.about")
        binding.navigationView.menu.findItem(R.id.nav_logout)?.title = LanguageUtils.getString(this, "dashboard.logout")

        // Update BottomNavigationView menu items
        binding.bottomNavigation.menu.findItem(R.id.newPayment)?.title = LanguageUtils.getString(this, "dashboard.new_payment")
        binding.bottomNavigation.menu.findItem(R.id.history)?.title = LanguageUtils.getString(this, "dashboard.history")
        binding.bottomNavigation.menu.findItem(R.id.printReceipt)?.title = LanguageUtils.getString(this, "dashboard.print_receipt")
        binding.bottomNavigation.menu.findItem(R.id.settings)?.title = LanguageUtils.getString(this, "dashboard.settings")

        // Re-setup the pie chart with the new language
        //setupPieChartInBottomSheet()
    }
}