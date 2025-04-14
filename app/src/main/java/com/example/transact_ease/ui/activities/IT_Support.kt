package com.example.transact_ease.ui.activities

import android.os.Bundle
import android.widget.RadioButton
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.databinding.ActivityDashboardBinding
import com.example.transact_ease.databinding.ActivityItSupportBinding

class IT_Support : AppCompatActivity() {

    private lateinit var binding:ActivityItSupportBinding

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

        binding.submitRequest.setOnClickListener {
            val issueType = binding.issueTypeSpinner.selectedItem.toString()
            val priority = findViewById<RadioButton>(binding.priorityGroup.checkedRadioButtonId)?.text
            val description = binding.issueDescription.text.toString()

            // Validate and submit logic here
        }
    }
}