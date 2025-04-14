package com.example.transact_ease.ui.activities

import android.os.Bundle
import android.widget.RadioButton
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.databinding.ActivityItSupportBinding
import com.example.transact_ease.utils.LanguageUtils

class IT_Support : AppCompatActivity() {

    private lateinit var binding: ActivityItSupportBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityItSupportBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        applyTranslations()

        binding.submitRequest.setOnClickListener {
            val issueType = binding.issueTypeSpinner.selectedItem.toString()
            val priority = findViewById<RadioButton>(binding.priorityGroup.checkedRadioButtonId)?.text
            val description = binding.issueDescription.text.toString()

            // Validate and submit logic here
        }
    }

    private fun applyTranslations() {
        binding.appTitle.text = LanguageUtils.getString(this, "it_support.banner")
        binding.submitRequest.text = LanguageUtils.getString(this, "it_support.submit_button")
        binding.attachScreenshot.text = LanguageUtils.getString(this, "it_support.attach_screenshot")
        binding.issueDescription.hint = LanguageUtils.getString(this, "it_support.description_hint")

        findViewById<TextView>(R.id.supportRequestTitle).text = LanguageUtils.getString(this, "it_support.title")
        findViewById<TextView>(R.id.issueTypeLabel).text = LanguageUtils.getString(this, "it_support.issue_type")
        findViewById<TextView>(R.id.priorityLabel).text = LanguageUtils.getString(this, "it_support.priority")
        findViewById<TextView>(R.id.recentTicketsTitle).text = LanguageUtils.getString(this, "it_support.recent_tickets")

        findViewById<RadioButton>(R.id.radioLow).text = LanguageUtils.getString(this, "it_support.priority_low")
        findViewById<RadioButton>(R.id.radioMedium).text = LanguageUtils.getString(this, "it_support.priority_medium")
        findViewById<RadioButton>(R.id.radioHigh).text = LanguageUtils.getString(this, "it_support.priority_high")
    }

    override fun onResume() {
        super.onResume()
        applyTranslations()
    }
}