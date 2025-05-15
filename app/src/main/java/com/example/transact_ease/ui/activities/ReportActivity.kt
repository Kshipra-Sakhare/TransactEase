package com.example.transact_ease.ui.activities

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.R

class ReportActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_report)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ReportFragment())
                .commit()
        }
    }
}