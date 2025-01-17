package com.example.transact_ease.ui.activity

import android.content.Intent
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Shader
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
import kotlin.system.exitProcess

class DashboardActivity : AppCompatActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var toggle: ActionBarDrawerToggle
    private lateinit var simplePieChart: PieChart


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize View Binding
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Set up edge-to-edge display
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Set up the ActionBarDrawerToggle
        toggle = ActionBarDrawerToggle(
            this,
            binding.drawerLayout,
            R.string.drawer_open,
            R.string.drawer_close
        )
        binding.drawerLayout.addDrawerListener(toggle)
        toggle.syncState()

        // Enable the hamburger menu
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        // Set up NavigationView click listener
        binding.navigationView.setNavigationItemSelectedListener(this)

        // Set up hamburger icon click listener
        binding.hamburger.setOnClickListener {
            binding.drawerLayout.open()
        }


        simplePieChart = findViewById(R.id.pieChart)
        setupSimplePieChart()

    }
    private fun getEntries(): ArrayList<PieEntry> {
        return arrayListOf(
            PieEntry(13f, "IzzyPay Smartcard"),
            PieEntry(23f, "IzzyPay QR"),
            PieEntry(17f, "Cash"),
            PieEntry(13f, "UPI"),
            PieEntry(10f, "Payment Gateway")
        )
    }

    private fun setupSimplePieChart() {
        val entries = getEntries()
        val dataSet = PieDataSet(entries, "")

        // Simple solid colors
        dataSet.colors = listOf(
            Color.parseColor("#4d5b84"),
            Color.parseColor("#677aa6"),
            Color.parseColor("#8a9ac1"),
            Color.parseColor("#acb8d5"),
            Color.parseColor("#cfd6e8")
        )

        val data = PieData(dataSet)
        data.setValueTextSize(18f)


        with(simplePieChart) {
            isRotationEnabled = false
            this.data = data
            description.isEnabled = false
            isDrawHoleEnabled = false
            legend.isEnabled = true
            legend.textSize = 12f
            setEntryLabelColor(Color.BLACK)
            setDrawEntryLabels(false)
            animateXY(1500,1500)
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
                startActivity(Intent(this@DashboardActivity,ViewProfile::class.java))
            }
            R.id.nav_resetpassword -> {
                startActivity(Intent(this@DashboardActivity, ConfirmNewPassword::class.java))
            }
            R.id.nav_settings -> {
                startActivity(Intent(this@DashboardActivity, Settings::class.java))
                Toast.makeText(this, "Settings Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_ITSupport -> {
                Toast.makeText(this, "IT Support Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_voidTransactions -> {
                Toast.makeText(this, "Void Transactions Clicked", Toast.LENGTH_SHORT).show()
                startActivity(Intent(this@DashboardActivity,voidTransactions::class.java))
            }
            R.id.nav_FAQs -> {
                startActivity(Intent(this@DashboardActivity,FAQActivity::class.java))
                Toast.makeText(this, "FAQs Clicked", Toast.LENGTH_SHORT).show()
            }
            R.id.nav_logout -> {
                AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes") { _, _ ->
                        // Clear session data
                        val sharedPreferences = getSharedPreferences("UserSession", MODE_PRIVATE)
                        val editor = sharedPreferences.edit()
                        editor.clear()
                        editor.apply()

                        // Redirect to the login screen
                        val intent = Intent(this, LoginActivity::class.java)
                        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        startActivity(intent)
                        finish()

                        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("No") { dialog, _ ->
                        // Dismiss the dialog
                        dialog.dismiss()
                    }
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
        startActivity(Intent(this@DashboardActivity, PaymentActivity::class.java))
    }

    fun onHistoryClicked(view: View) {
        startActivity(Intent(this@DashboardActivity, Transaction_History::class.java))
    }
    fun onSettingsClicked(view: View) {
        startActivity(Intent(this@DashboardActivity, Settings::class.java))
    }
}