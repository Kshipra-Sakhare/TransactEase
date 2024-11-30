package com.example.transact_ease.ui.activity

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

class Settings : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
val spinnerlanguage = findViewById<Spinner>(R.id.spinnerLanguage)

        // Create an ArrayAdapter using the string array and a default spinner layout
        val adapter = ArrayAdapter.createFromResource(
            this,
            R.array.language_list,
            android.R.layout.simple_spinner_item
        ).apply {
            // Specify the layout to use when the list of choices appears
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // Apply the adapter to the spinner
        spinnerlanguage.adapter = adapter

        // Set up a listener to handle selection
        spinnerlanguage.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                // Handle item selection
                val selectedPeriod = parent.getItemAtPosition(position).toString()

                // Update analytics based on selected time period
                when (selectedPeriod) {
                    "Select an Option" -> onSelectSelected()
                    "English" -> onEnglishSelected()
                    "Hindi" -> onHindiSelected()
                    "Marathi" -> onMarathiSelected()
                    "Chinese" -> onChineseSelected()
                }

                // Optional: Show a toast to confirm selection
                Toast.makeText(this@Settings, "Selected: $selectedPeriod", Toast.LENGTH_SHORT).show()
            }

            override fun onNothingSelected(parent: AdapterView<*>) {
                // Optional: Handle case where nothing is selected
            }
        }
    }

    private fun onEnglishSelected() {
        Toast.makeText(this@Settings, "HIIIIIIII", Toast.LENGTH_SHORT)
            .show()
    }
    private fun onHindiSelected() {
        Toast.makeText(this@Settings, "HIIIIIIII", Toast.LENGTH_SHORT)
            .show()
    }
    private fun onMarathiSelected() {
        Toast.makeText(this@Settings, "HIIIIIIII", Toast.LENGTH_SHORT)
            .show()
    }
    private fun onChineseSelected() {
        Toast.makeText(this@Settings, "HIIIIIIII", Toast.LENGTH_SHORT)
            .show()
    }
    private fun onSelectSelected() {
        Toast.makeText(this@Settings, "HIIIIIIII", Toast.LENGTH_SHORT)
            .show()
    }
}


