package com.example.transact_ease.ui.activities.reports

import android.os.Bundle
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import android.content.Intent
import com.example.transact_ease.ui.activities.DashboardActivity

class ReportActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_report)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this@ReportActivity, DashboardActivity::class.java))
    }
    fun onSettlementReportCardClicked(view: View) {

    }
    fun onTransactionReportCardClicked(view: View) {
        startActivity(Intent(this@ReportActivity, TransactionReportActivity::class.java))
    }
}