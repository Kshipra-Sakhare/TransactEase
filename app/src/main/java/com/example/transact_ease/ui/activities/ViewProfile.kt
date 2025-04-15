package com.example.transact_ease.ui.activities

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.data.model.UserLogin.UserResponse
import com.example.transact_ease.utils.LanguageUtils

class ViewProfile : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view_profile)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        applyTranslations()
        loadUserProfile()
    }

    private fun applyTranslations() {
        findViewById<TextView>(R.id.tvBanner).text = LanguageUtils.getString(this, "profile.banner")
        findViewById<TextView>(R.id.btnBack).text = LanguageUtils.getString(this, "profile.back_button")
    }

    private fun loadUserProfile() {
        val userProfile = ResponseData.getFromPreferences(this)
        userProfile?.let { profile ->
            findViewById<TextView>(R.id.tvName)?.text = profile.fullname
            findViewById<TextView>(R.id.tvMobile)?.text = profile.phonenumber
            findViewById<TextView>(R.id.tvEmail)?.text = profile.email
            findViewById<TextView>(R.id.tvEmployeeId)?.text = profile.employeeid
            findViewById<TextView>(R.id.tvRole)?.text = profile.role
        } ?: run {
            Toast.makeText(this, LanguageUtils.getString(this, "profile.data_not_available"), Toast.LENGTH_SHORT).show()
        }
    }

    fun onBackButtonClicked(view: View) {
        startActivity(Intent(this, DashboardActivity::class.java))
    }

    override fun onResume() {
        super.onResume()
        applyTranslations()
    }
}