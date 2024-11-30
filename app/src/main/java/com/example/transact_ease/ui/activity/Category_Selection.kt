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

class Category_Selection : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_category_selection)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Step 1: Define the Spinner
        val spinner = findViewById<Spinner>(R.id.category_selection_list)

        // Step 2: Define the Data Source
        val items = listOf("Select an option", "Hospital", "E-commerce", "Travel & Tourism", "Education", "Retail", "Restaurants", "Subscription Services", "Utility Payments")


        // Step 3: Create an ArrayAdapter
        val adapter = ArrayAdapter(
            this, // Context
            android.R.layout.simple_spinner_item, // Layout for each item
            items // Data source
        )
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)

        // Step 4: Attach the Adapter to the Spinner
        spinner.adapter = adapter

        // Step 5: Handle Spinner Item Selection
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val selectedItem = parent?.getItemAtPosition(position).toString()
                val amount = intent.getStringExtra("Amount")

                if(selectedItem!="Select an option"){
                    val intent = Intent(this@Category_Selection,Select_Payment_Option::class.java)
                    intent.putExtra("Amount",amount.toString())
                    startActivity(intent)
                }


            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // Handle no selection if needed
            }
        }

    }
}