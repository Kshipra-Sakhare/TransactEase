package com.example.transact_ease.ui.activities

import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Bundle
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.example.transact_ease.R
import com.example.transact_ease.utils.LanguageManager
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.PcscProvider
import com.github.devnied.emvnfccard.parser.EmvTemplate

class Card_Capture : AppCompatActivity(), NfcAdapter.ReaderCallback {

    private var mNfcAdapter: NfcAdapter? = null
    private val TAG = "NFC_APP"
    private lateinit var tapAnimation: LottieAnimationView
    private lateinit var languageManager: LanguageManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card_capture)

        // Initialize language manager
        languageManager = LanguageManager(this)

        // Update UI with translated text
        updateUITexts()

        // Find the Lottie animation view
        tapAnimation = findViewById(R.id.tapAnimation)

        // Play animation when the app starts
        try {
            tapAnimation.playAnimation()
        } catch (e: Exception) {
            Log.e(TAG, "Error playing Lottie animation", e)
            Toast.makeText(this, "Animation failed to load", Toast.LENGTH_SHORT).show()
        }

        // Initialize NFC adapter
        mNfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (mNfcAdapter == null) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "card_capture.nfc_not_available"),
                Toast.LENGTH_SHORT
            ).show()
        } else if (!mNfcAdapter!!.isEnabled) {
            Toast.makeText(
                this,
                LanguageUtils.getString(this, "card_capture.nfc_disabled"),
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onResume() {
        super.onResume()

        // Ensure the animation plays if it's not already playing
        try {
            if (!tapAnimation.isAnimating) {
                tapAnimation.playAnimation()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error resuming Lottie animation", e)
        }

        // Start NFC reader mode
        mNfcAdapter?.enableReaderMode(
            this,
            this,
            NfcAdapter.FLAG_READER_NFC_A or
                    NfcAdapter.FLAG_READER_NFC_B or
                    NfcAdapter.FLAG_READER_NFC_F or
                    NfcAdapter.FLAG_READER_NFC_V or
                    NfcAdapter.FLAG_READER_NFC_BARCODE or
                    NfcAdapter.FLAG_READER_NO_PLATFORM_SOUNDS,
            Bundle().apply {
                putInt(NfcAdapter.EXTRA_READER_PRESENCE_CHECK_DELAY, 250)
            }
        )
    }

    override fun onPause() {
        super.onPause()
        // Pause the animation when the activity is paused
        try {
            tapAnimation.pauseAnimation()
        } catch (e: Exception) {
            Log.e(TAG, "Error pausing Lottie animation", e)
        }
        mNfcAdapter?.disableReaderMode(this)
    }

    override fun onTagDiscovered(tag: Tag?) {
        tag?.let {
            val isoDep = IsoDep.get(tag)
            isoDep?.let {
                try {
                    isoDep.connect()

                    val provider = PcscProvider()
                    provider.setTagCom(isoDep)

                    val config = EmvTemplate.Config()
                        .setContactLess(true)
                        .setReadAllAids(true)
                        .setReadTransactions(true)
                        .setReadCplc(false)
                        .setRemoveDefaultParsers(false)

                    val emvTemplate = EmvTemplate.Builder()
                        .setProvider(provider)
                        .setConfig(config)
                        .build()

                    val card = emvTemplate.readEmvCard()
                    runOnUiThread {
                        // Stop the animation once card is detected
                        try {
                            tapAnimation.pauseAnimation()
                        } catch (e: Exception) {
                            Log.e(TAG, "Error pausing Lottie animation on card detection", e)
                        }

                        if (card != null) {
                            val cardNumber = card.cardNumber ?: "Unknown"
                            val expiryDate = card.expireDate ?: "Unknown"

                            Toast.makeText(
                                this,
                                LanguageUtils.getString(
                                    this,
                                    "card_capture.card_detected",
                                    cardNumber,
                                    expiryDate
                                ),
                                Toast.LENGTH_LONG
                            ).show()

                            Log.d(TAG, "Card Number: $cardNumber")
                            Log.d(TAG, "Expiry Date: $expiryDate")

                            val transactionAmount = intent.getStringExtra("transactionAmount") ?: "N/A"
                            val intent = Intent(this@Card_Capture, PinInputScreen::class.java)
                            Log.d("Transactease", "Transaction Amount in card capture $transactionAmount")
                            intent.putExtra("transactionAmount", transactionAmount)
                            intent.putExtra("instrumentNumber", cardNumber)
                            startActivity(intent)
                        } else {
                            Toast.makeText(
                                this,
                                LanguageUtils.getString(this, "card_capture.card_reading_failed"),
                                Toast.LENGTH_SHORT
                            ).show()
                            Log.d(TAG, "Card reading returned null")
                        }
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    Log.e(TAG, "Exception while reading card", e)
                } finally {
                    try {
                        if (isoDep.isConnected) {
                            isoDep.close()
                        }
                    } catch (e: Exception) {
                        Log.e(TAG, "Error closing IsoDep", e)
                    }
                }
            }
        }
    }

    private fun updateUITexts() {
        findViewById<TextView>(R.id.tapInstruction).text =
            LanguageUtils.getString(this, "card_capture.tap_instruction")
    }
}