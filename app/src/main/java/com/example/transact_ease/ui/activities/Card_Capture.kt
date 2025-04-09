package com.example.transact_ease.ui.activities

import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.example.transact_ease.R
import com.example.transact_ease.utils.PcscProvider
import com.github.devnied.emvnfccard.parser.EmvTemplate

class Card_Capture : AppCompatActivity(), NfcAdapter.ReaderCallback {

    private var mNfcAdapter: NfcAdapter? = null
    private val TAG = "NFC_APP"

    private lateinit var tapAnimation: LottieAnimationView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card_capture)

        // Find the Lottie animation view
        tapAnimation = findViewById(R.id.tapAnimation)

        // Play animation when the app starts
        tapAnimation.playAnimation()

        // added part

//        Handler(Looper.getMainLooper()).postDelayed({
//            val transactionId = intent.getStringExtra("transactionId")?:"N/A"
//            val intent = Intent(this, PinInputScreen::class.java)
//            Log.d("TRANSACTEASE", "received TID"+transactionId)
//            intent.putExtra("transactionId", transactionId)
//            startActivity(intent)
//            finish() // Close the current activity
//        }, 3000)

        // till this

        // Initialize NFC adapter
        mNfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (mNfcAdapter == null) {
            Toast.makeText(this, "NFC is not available on this device", Toast.LENGTH_SHORT).show()
        } else if (!mNfcAdapter!!.isEnabled) {
            Toast.makeText(this, "NFC is disabled", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onResume() {
        super.onResume()

        // Ensure the animation plays if it's not already playing
        if (!tapAnimation.isAnimating) {
            tapAnimation.playAnimation()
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
        tapAnimation.pauseAnimation()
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
                        tapAnimation.pauseAnimation()

                        if (card != null) {
                            val cardNumber = card.cardNumber ?: "Unknown"
                            val expiryDate = card.expireDate ?: "Unknown"

                            Toast.makeText(
                                this,
                                "Card: $cardNumber\nExpiry: $expiryDate",
                                Toast.LENGTH_LONG
                            ).show()

                            Log.d(TAG, "Card Number: $cardNumber")
                            Log.d(TAG, "Expiry Date: $expiryDate")

                            val transactionAmount = intent.getStringExtra("transactionAmount") ?: "N/A" // Get the amount from the received intent
                            val intent = Intent(this@Card_Capture, PinInputScreen::class.java)
                            Log.d("Transactease", "Transaction Amount in card capture $transactionAmount")
                            intent.putExtra("transactionAmount", transactionAmount) // Pass the amount correctly
                            intent.putExtra("Instrument_Number",cardNumber)
                            startActivity(intent)
                        } else {
                            Toast.makeText(this, "Card reading failed", Toast.LENGTH_SHORT).show()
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
}
