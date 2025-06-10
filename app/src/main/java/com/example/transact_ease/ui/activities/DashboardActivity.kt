package com.example.transact_ease.ui.activities

import android.app.DatePickerDialog
import android.content.Intent
import android.graphics.Color
import android.icu.util.Calendar
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.appcompat.app.AlertDialog
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Dashboard.DashboardRequest
import com.example.transact_ease.data.model.Dashboard.DashboardResponse
import com.example.transact_ease.data.model.Dashboard.PaymentMode
import com.example.transact_ease.data.model.Dashboard.SalesData
import com.example.transact_ease.data.model.TransactionSummary.Transaction
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.databinding.ActivityDashboardBinding
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.ui.activities.reports.ReportActivity
import com.example.transact_ease.ui.activities.resetpassword.ResetPassword
import com.example.transact_ease.ui.adapters.TransactionAdapter
import com.example.transact_ease.utils.AppConfig
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.TransactionUtils
import com.example.transact_ease.voidTransactions
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.highlight.Highlight
import com.github.mikephil.charting.listener.OnChartValueSelectedListener
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.navigation.NavigationView
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.util.Locale
import kotlin.system.exitProcess

class DashboardActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var salesAmountTextView: TextView
    private lateinit var totalOrdersTextView: TextView
    private lateinit var pieChartEntries: List<PieEntry>
    private lateinit var transactionAdapter: TransactionAdapter
    private lateinit var bottomSheetDialog: BottomSheetDialog
    val TAG = "TransactEase"

    private val transactionList = mutableListOf<Transaction>()

    // Activity result launcher for SIM Configuration
    private val simConfigurationLauncher = registerForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.StartActivityForResult()
    ) { result ->
        when (result.resultCode) {
            -1 -> { // RESULT_OK is -1 in Android
                val data = result.data
                if (data != null) {
                    Toast.makeText(
                        applicationContext,
                        "Result:  " + data.getStringExtra("resp_data"),
                        Toast.LENGTH_LONG
                    ).show()
                    Toast.makeText(
                        applicationContext,
                        "Result:  " + data.getStringExtra("message"),
                        Toast.LENGTH_LONG
                    ).show()

                    val respData = data.getStringExtra("resp_data")
                    val message = data.getStringExtra("message")

                    Log.d(TAG, "Response:$respData")
                    Log.d(TAG, "Response Message:$message")
                }
            }

            0 -> {  // RESULT_CANCELED is 0 in Android
                Toast.makeText(applicationContext, "Result failed", Toast.LENGTH_LONG).show()
            }

            else -> {
                Toast.makeText(applicationContext, "Contact WLPAY APPLICATION", Toast.LENGTH_LONG)
                    .show()
            }
        }
    }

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

        setUpDashboardData()
        // Update UI texts with translations
        updateUITexts()
    }

    private fun setUpDashboardData() {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)
        if (token == null) {
            Log.e(TAG, "User not authenticated. JWT token missing.")
            return
        }

        // Show loading indicators
        binding.progressBar.visibility = View.VISIBLE

        val userProfile = ResponseData.getFromPreferences(this)
        val userId = userProfile?.email
        val fromDate = TransactionUtils.createTimestamp().toString()
        val toDate = TransactionUtils.createTimestamp().toString()

        val request = DashboardRequest(userId.toString(), "Merchant Operator", fromDate, toDate, "1D", "030524100000069", "1943973U")
        Log.d(TAG,request.toString())
        RetrofitClient.instance.getDashboardData("Bearer $token", request)
            .enqueue(object : Callback<DashboardResponse> {
                override fun onResponse(call: Call<DashboardResponse>, response: Response<DashboardResponse>) {
                    // Hide loading indicators
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful) {
                        response.body()?.let { dashboardResponse ->
                            Log.d(TAG, "In Dashboard Activity API Response: $dashboardResponse")
                            if (dashboardResponse.responseCode == "0") {
                                // Make sure there's response data
                                if (dashboardResponse.responseData.isNotEmpty()) {
                                    val salesData = dashboardResponse.responseData[0]
                                    Log.d(TAG, "${salesData}")

                                    // Update sales amount and orders count
                                    updateDashboardSummary(salesData)

                                    // Update transactions list with top 5 transactions
                                    updateTransactionsList(salesData.topFiveTxn)

                                    // Update pie chart with payment mode data
                                    Log.d(TAG, "Payment Mode Data: ${salesData.paymentMode}")
                                    updatePieChartWithApiData(salesData.paymentMode)
                                } else {
                                    Log.e(TAG, "Dashboard response data is empty")
                                }
                            } else {
                                Log.e(TAG, "Dashboard API error: ${dashboardResponse.responseDesc}")
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e(TAG, "Dashboard API error: $errorBody")
                    }
                }

                override fun onFailure(call: Call<DashboardResponse>, t: Throwable) {
                    // Hide loading indicators
                    binding.progressBar?.visibility = View.GONE

                    Log.e(TAG, "Dashboard API failure: ${t.message}", t)
                }
            })
    }

    private fun updateDashboardSummary(salesData: SalesData) {
        val currentLocale = Locale(LanguageUtils.getCurrentLanguage())
        val numberFormat = NumberFormat.getNumberInstance(currentLocale)

        // Update the TextViews with formatted values
        binding.salesAmount.text = numberFormat.format(salesData.totalSales)
        binding.totalOrdersCount.text = numberFormat.format(salesData.totalOrders)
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
        transactionAdapter = TransactionAdapter(transactionList) { transactionId, transactionDateTime ->
            val intent = Intent(this, viewReceipt::class.java)
            intent.putExtra("transactionId", transactionId)
            intent.putExtra("transactionDateTime", transactionDateTime)
            startActivity(intent)
        }
        recyclerView.adapter = transactionAdapter

        if(transactionList.isEmpty()){
            binding.recentTransactionsTitle.text = "${LanguageUtils.getString(this, "dashboard.recent_transactions")} \n\n ${LanguageUtils.getString(this, "dashboard.no_transactions")}"
        }
    }

    private fun updateTransactionsList(transactions: List<com.example.transact_ease.data.model.Dashboard.Transaction>) {
        // Clear existing transactions
        transactionList.clear()

        // Map Dashboard.Transaction to TransactionSummary.Transaction
        transactions.forEach { dashboardTxn ->
            try {
                val transaction = Transaction(
                    number = dashboardTxn.transactionid,
                    amount = dashboardTxn.transactionamount,
                    time = dashboardTxn.transactiondate,
                    // Convert the status string to an integer status code
                    checkIcon = convertStatusToIcon(dashboardTxn.transactionstatus.toString()),
                    type = dashboardTxn.transactionmode,
                )
                transactionList.add(transaction)
            } catch (e: Exception) {
                Log.e(TAG, "Error mapping transaction: ${e.message}")
            }
        }

        // Notify adapter about data change
        transactionAdapter.notifyDataSetChanged()

        // Update "no transactions" message if needed
        if (transactionList.isEmpty()) {
            binding.recentTransactionsTitle.text = "${LanguageUtils.getString(this, "dashboard.recent_transactions")} \n\n ${LanguageUtils.getString(this, "dashboard.no_transactions")}"
        } else {
            binding.recentTransactionsTitle.text = LanguageUtils.getString(this, "dashboard.recent_transactions")
        }
    }

    // Helper function to convert status string to icon code
    private fun convertStatusToIcon(status: String): Int {
        return when (status.lowercase()) {
            "0" -> R.drawable.cross   //Initiated(only create request sent)
            "1" -> R.drawable.circle_background    //Pending(create request sent confirm not sent)
            "2" -> R.drawable.correct
            else -> R.drawable.circle_background // Default icon
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.nav_profile -> startActivity(Intent(this, ViewProfile::class.java))
            R.id.nav_resetpassword -> startActivity(Intent(this, ResetPassword::class.java))
            R.id.nav_settings -> startActivity(Intent(this, Settings::class.java))
            R.id.nav_report -> startActivity(Intent(this, ReportActivity::class.java))
            R.id.nav_ITSupport -> startActivity(Intent(this, IT_Support::class.java))
            R.id.nav_SIMConfiguration -> performSIMConfiguration()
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

    private fun performSIMConfiguration() {
        // Check if the Worldline Pay app is installed
        if (isPackageExisted(AppConfig.IS_PACKAGE_CHECK)) {

            val intent = Intent().apply {
                action = "com.example.menusample.YOUR_ACTION_CONFIG"
                putExtra("actionId", AppConfig.NETWORK)
                putExtra("action", AppConfig.ACTION)
                putExtra("package", AppConfig.PACKAGE_NAME)
            }
            simConfigurationLauncher.launch(intent)
        } else {
            Toast.makeText(this, "Please Install WLPAY Application", Toast.LENGTH_SHORT).show()
        }
    }

    private fun isPackageExisted(packageName: String): Boolean {
        return try {
            packageManager.getPackageInfo(packageName, 0)
            true
        } catch (e: Exception) {
            false
        }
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

        // Initialize chart with empty data (will be populated when API data arrives)
        initializePieChart(pieChart, methodAmountTextView)

        val dateButton = view.findViewById<Button>(R.id.analyticsDateButton)
        dateButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            val datePickerDialog = DatePickerDialog(
                this,
                { _, year, month, day ->
                    // Update button text with selected date
                    dateButton.text = "${day}/${month + 1}/$year"

                    val selectedDate = String.format("%04d-%02d-%02d", year, month + 1, day)

                    // ✅ Fetch API data for selected date and update pie chart
                    fetchAnalyticsDataByDate(selectedDate)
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
    }

    private fun initializePieChart(
        pieChart: PieChart,
        methodAmountTextView: TextView,
        paymentModes: List<PaymentMode> = listOf()
    ) {
        // Create entries based on API data or use empty list
        val entries = if (paymentModes.isNotEmpty()) {
            // Create entries from payment modes data
            paymentModes.map { mode ->
                val displayName = getLocalizedPaymentModeName(mode.paymentMode)
                PieEntry(mode.totalTransactionAmount.toFloat(), displayName)
            }
        } else {
            // Default entries if no data provided
            listOf(
                PieEntry(0f, LanguageUtils.getString(this, "payment_method.izzy_smartcard")),
                PieEntry(0f, LanguageUtils.getString(this, "payment_method.izzy_qr")),
                PieEntry(0f, LanguageUtils.getString(this, "payment_method.cash")),
                PieEntry(0f, LanguageUtils.getString(this, "payment_method.upi")),
                PieEntry(0f, LanguageUtils.getString(this, "payment_method.payment_gateway"))
            )
        }.sortedByDescending { it.value }

        // Store entries for future reference
        pieChartEntries = entries

        // Define color palette
        val colorPalette = listOf(
            Color.parseColor("#03045E"),
            Color.parseColor("#023E8A"),
            Color.parseColor("#0077B6"),
            Color.parseColor("#0096C7"),
            Color.parseColor("#00B4D8"),
            Color.parseColor("#48CAE4"),
            Color.parseColor("#90E0EF"),
            Color.parseColor("#ADE8F4"),
            Color.parseColor("#CAF0F8")
        )

        // Configure dataset
        val dataSet = PieDataSet(entries, "").apply {
            colors = colorPalette.take(entries.size)
            setDrawValues(true)
            valueTextSize = 12f
            valueTextColor = Color.WHITE
        }

        // Configure number formatting based on current locale
        val currentLocale = Locale(LanguageUtils.getCurrentLanguage())
        val numberFormat = NumberFormat.getNumberInstance(currentLocale)

        val data = PieData(dataSet).apply {
            setValueTextSize(12f)
            // Format values as percentages
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val total = entries.sumOf { it.value.toDouble() }
                    // Handle case where total might be zero
                    if (total <= 0) return "0%"
                    val percentage = (value / total.toFloat()) * 100
                    return numberFormat.format(percentage) + "%"
                }
            })
        }

        // Configure pie chart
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

            // Update the onValueSelected listener for interaction
            setOnChartValueSelectedListener(object : OnChartValueSelectedListener {
                override fun onValueSelected(e: Entry?, h: Highlight?) {
                    if (e is PieEntry) {
                        val method = e.label
                        val amount = e.value

                        methodAmountTextView.text = "${LanguageUtils.getString(
                            this@DashboardActivity,
                            "dashboard.method"
                        )}: $method\n${
                            LanguageUtils.getString(
                                this@DashboardActivity,
                                "dashboard.amount"
                            )
                        }: ₹${numberFormat.format(amount)}"
                    }
                }

                override fun onNothingSelected() {
                    methodAmountTextView.text = ""
                }
            })

            // Refresh the chart
            invalidate()
        }
    }

    private fun getLocalizedPaymentModeName(paymentMode: String): String {
        // Map API payment mode names to localization keys
        val localizationKey = when(paymentMode.lowercase()) {
            "izzy_smartcard", "izzypay smartcard" -> "payment_method.izzy_smartcard"
            "izzy_qr", "izzypay qr" -> "payment_method.izzy_qr"
            "cash" -> "payment_method.cash"
            "upi" -> "payment_method.upi"
            "payment_gateway" -> "payment_method.payment_gateway"
            else -> null
        }

        // Return localized string if key exists, otherwise use original name
        return if (localizationKey != null) {
            LanguageUtils.getString(this, localizationKey)
        } else {
            paymentMode  // Fallback to original name if no localization key is found
        }
    }

    private fun updatePieChartWithApiData(paymentModes: List<PaymentMode>) {
        if (::bottomSheetDialog.isInitialized) {
            val pieChart = bottomSheetDialog.findViewById<PieChart>(R.id.bottomSheetPieChart)
            val methodAmountTextView = bottomSheetDialog.findViewById<TextView>(R.id.bottomSheetMethodAmountTextView)

            if (pieChart != null && methodAmountTextView != null) {
                // Initialize pie chart with actual API data
                initializePieChart(pieChart, methodAmountTextView, paymentModes)
            }
        }
    }

    private fun fetchAnalyticsDataByDate(selectedDate: String) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)
        if (token == null) {
            Log.e(TAG, "User not authenticated. JWT token missing.")
            return
        }

        val userProfile = ResponseData.getFromPreferences(this) ?: return
        val userId = userProfile.uid ?: return
        val userRole = "Merchant Operator" // or fetch from profile if dynamic
        val mid = "030524100000069"
        val tid = "1943973U"

        val fromDateTime = "${selectedDate}T00:00:00Z"
        val toDateTime = "${selectedDate}T23:59:59Z"


        val request = DashboardRequest(
            userId = userId.toString(),
            userRole = userRole,
            fromDate = fromDateTime,
            toDate = toDateTime,
            period = "1D",
            mid = mid,
            tid = tid
        )

        RetrofitClient.instance.getDashboardData("Bearer $token", request)
            .enqueue(object : Callback<DashboardResponse> {
                override fun onResponse(call: Call<DashboardResponse>, response: Response<DashboardResponse>) {
                    // Hide loading indicators
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful) {
                        response.body()?.let { dashboardResponse ->
                            Log.d(TAG, "In Dashboard Activity API Response: $dashboardResponse")
                            if (dashboardResponse.responseCode == "0") {
                                // Make sure there's response data
                                if (dashboardResponse.responseData.isNotEmpty()) {
                                    val salesData = dashboardResponse.responseData[0]
                                    Log.d(TAG, "${salesData}")

                                    // Update sales amount and orders count
                                    updateDashboardSummary(salesData)

                                    // Update transactions list with top 5 transactions
                                    updateTransactionsList(salesData.topFiveTxn)

                                    // Update pie chart with payment mode data
                                    Log.d(TAG, "Payment Mode Data: ${salesData.paymentMode}")
                                    updatePieChartWithApiData(salesData.paymentMode)
                                } else {
                                    Log.e(TAG, "Dashboard response data is empty")
                                }
                            } else {
                                Log.e(TAG, "Dashboard API error: ${dashboardResponse.responseDesc}")
                            }
                        }
                    } else {
                        val errorBody = response.errorBody()?.string()
                        Log.e(TAG, "Dashboard API error: $errorBody")
                    }
                }

                override fun onFailure(call: Call<DashboardResponse>, t: Throwable) {
                    // Hide loading indicators
                    binding.progressBar?.visibility = View.GONE

                    Log.e(TAG, "Dashboard API failure: ${t.message}", t)
                }
            })
    }

    private fun updateUITexts() {
        // Update top bar
        binding.appTitle.text = LanguageUtils.getString(this, "dashboard.app_title")

        // Update view analytics button
        binding.viewAnalytics.text = LanguageUtils.getString(this, "dashboard.view_analytics")

        // Update horizontal bar
        binding.salesAmountLabel.text = LanguageUtils.getString(this, "dashboard.sales_amount_label")
        binding.totalOrdersLabel.text = LanguageUtils.getString(this, "dashboard.total_orders_label")

        // Get current locale based on the selected language
        val currentLocale = Locale(LanguageUtils.getCurrentLanguage())

        // Format numbers according to locale for sales amount and total orders
        val salesAmountValue = binding.salesAmount.text.toString().toDoubleOrNull() ?: 0.0
        val totalOrdersValue = binding.totalOrdersCount.text.toString().toDoubleOrNull() ?: 0.0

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
        binding.navigationView.menu.findItem(R.id.nav_SIMConfiguration)?.title = LanguageUtils.getString(this, "dashboard.sim_configuration")
        binding.navigationView.menu.findItem(R.id.nav_voidTransactions)?.title = LanguageUtils.getString(this, "dashboard.void_transactions")
        binding.navigationView.menu.findItem(R.id.nav_FAQs)?.title = LanguageUtils.getString(this, "dashboard.faqs")
        binding.navigationView.menu.findItem(R.id.nav_about)?.title = LanguageUtils.getString(this, "dashboard.about")
        binding.navigationView.menu.findItem(R.id.nav_logout)?.title = LanguageUtils.getString(this, "dashboard.logout")

        // Update BottomNavigationView menu items
        binding.bottomNavigation.menu.findItem(R.id.newPayment)?.title = LanguageUtils.getString(this, "dashboard.new_payment")
        binding.bottomNavigation.menu.findItem(R.id.history)?.title = LanguageUtils.getString(this, "dashboard.history")
        binding.bottomNavigation.menu.findItem(R.id.printReceipt)?.title = LanguageUtils.getString(this, "dashboard.print_receipt")
        binding.bottomNavigation.menu.findItem(R.id.settings)?.title = LanguageUtils.getString(this, "dashboard.settings")
    }
}