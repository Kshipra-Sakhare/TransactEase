package com.example.transact_ease.ui.activity

import android.os.Bundle
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R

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

        val FAQS = findViewById<TextView>(R.id.FAQQuestions)
        FAQS.text = "1. Why does my POS app crash when I try to open it?\n" +
                "Answer: The app may be crashing due to a corrupted database, insufficient storage, or an outdated app version. Try clearing the app's cache or reinstalling it.\n\n" +
                "2. Why is the POS app not accepting card payments?\n" +
                "Answer: Ensure that your card reader is properly connected. Check for software or hardware issues, such as a faulty reader or outdated payment gateway integrations.\n\n" +
                "3. Why does my POS system show incorrect prices during checkout?\n" +
                "Answer: Verify that the product database is correctly synced, check for tax misconfigurations, or review any discounts or promotional pricing applied at the checkout.\n\n" +
                "4. Why is my POS unable to process UPI transactions?\n" +
                "Answer: Check if the UPI integration is working properly and if there’s an internet connectivity issue. Ensure that UPI services are properly enabled and updated in your settings.\n\n" +
                "5. How do I fix an issue where the POS system doesn’t print receipts?\n" +
                "Answer: Ensure that the printer is correctly connected (via Bluetooth, USB, or Wi-Fi). Check the paper roll, printer settings, and whether the printer driver is installed properly.\n\n" +
                "6. Why is the POS terminal not detecting the barcode scanner?\n" +
                "Answer: Check the connection between the scanner and the POS device. If using Bluetooth, ensure it’s paired. Test the scanner with other devices to ensure it’s working.\n\n" +
                "7. What should I do if my POS application is freezing during transactions?\n" +
                "Answer: Restart the app and clear its cache. Ensure the device has enough processing power and memory. If the problem persists, check for any app updates or reinstall.\n\n" +
                "8. Why is the POS system not syncing sales data to the cloud?\n" +
                "Answer: Ensure your device is connected to the internet. Check if there’s an issue with the cloud server or if your POS app needs an update for syncing functionality.\n\n" +
                "9. How can I resolve the issue where my POS system is not accepting mobile wallet payments?\n" +
                "Answer: Check the wallet integration settings, ensure the latest updates are installed, and verify the mobile wallet service is working in your area or region.\n\n" +
                "10. What can I do if my POS system shows a \"payment declined\" error for every transaction?\n" +
                "Answer: This could be a problem with the payment gateway, card network, or user authentication. Check if your payment provider is facing any issues, and confirm the card is valid.\n\n" +
                "11. Why am I getting a \"network error\" when trying to process payments?\n" +
                "Answer: Ensure the POS device has a stable internet connection. If using Wi-Fi, check the signal strength. Also, check for any outages or disruptions from the payment processor or network provider.\n\n" +
                "12. How can I fix issues with the POS system showing wrong change due to payment errors?\n" +
                "Answer: Check for input errors, such as incorrect amounts entered or mismatched currency denominations. Ensure the cash drawer settings are properly configured.\n\n" +
                "13. Why is the POS screen showing a black screen after login?\n" +
                "Answer: This may be caused by an app crash or UI rendering issue. Restart the device and try logging in again. If the issue persists, check for software updates or reinstall the app.\n\n" +
                "14. Why does the POS app display incorrect sales reports or totals?\n" +
                "Answer: Ensure your tax settings are correct, check for synchronization errors, and verify that there are no duplicate transactions or calculation issues in the app.\n\n" +
                "15. How can I fix a POS system that keeps disconnecting from the printer?\n" +
                "Answer: Check the connection method (Wi-Fi, Bluetooth, USB). Restart the printer and the POS device. If using Bluetooth, ensure the devices are correctly paired and within range.\n\n" +
                "16. Why does the POS terminal fail to process loyalty card redemptions?\n" +
                "Answer: Ensure the loyalty program is active, the card is valid, and the system is properly syncing with the backend server to process rewards.\n\n" +
                "17. How do I resolve issues with the POS system not recognizing the cash drawer?\n" +
                "Answer: Check the cash drawer's connection to the POS system. If it's connected via a USB or serial port, verify that the port is working properly. Reboot the POS system.\n\n" +
                "18. What should I do if the POS app shows an \"Authentication Failed\" error during login?\n" +
                "Answer: Double-check the login credentials, including username and password. Ensure the POS app has the correct user permissions and verify that the authentication server is functioning.\n\n" +
                "19. How can I fix the issue of my POS system not updating inventory correctly?\n" +
                "Answer: Ensure that the inventory sync functionality is working and that there is no issue with the backend server or internet connection. Check that the product database is up to date.\n\n" +
                "20. Why is my POS system not processing gift card payments?\n" +
                "Answer: Verify that the gift card system is integrated and enabled. Ensure the gift card balance is available and check for any updates or issues with the gift card provider or POS app integration.\n"

    }
}