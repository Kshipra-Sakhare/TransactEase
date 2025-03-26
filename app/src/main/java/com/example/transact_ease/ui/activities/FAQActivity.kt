package com.example.transact_ease.ui.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.FAQ.FAQ
import com.example.transact_ease.ui.adapters.FAQAdapter

class FAQActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_faqactivity)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val faqList = listOf(
            FAQ("Why does my POS app crash?", "The app may be crashing due to a corrupted database, insufficient storage, or an outdated app version. Try clearing the app's cache or reinstalling it."),
            FAQ("Why isn’t the POS accepting cards?", "Ensure that your card reader is properly connected. Check for software or hardware issues."),
            FAQ("Why are checkout prices incorrect?", "Verify that the product database is correctly synced, and check for tax misconfigurations."),
            FAQ("Why can’t the POS process UPI?", "Check if the UPI integration is working properly and if there’s an internet connectivity issue."),
            FAQ("Why doesn’t the POS print receipts?", "Ensure that the printer is correctly connected and check the paper roll and printer settings."),
            FAQ("Why isn’t the barcode scanner detected?", "Check the connection between the scanner and the POS device. Test the scanner with other devices."),
            FAQ("What if the app freezes during transactions?", "Restart the app, clear its cache, and ensure the device has enough processing power."),
            FAQ("Why isn’t sales data syncing?", "Ensure your device is connected to the internet and check for cloud server issues."),
            FAQ("Why won’t the POS accept wallets?", "Check the wallet integration settings and verify the mobile wallet service in your region."),
            FAQ("Why are payments always declined?", "This could be a problem with the payment gateway or user authentication. Check for issues with the provider.")

        )

        val recyclerView: RecyclerView = findViewById(R.id.recyclerViewFAQs)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = FAQAdapter(faqList)

    }
}
