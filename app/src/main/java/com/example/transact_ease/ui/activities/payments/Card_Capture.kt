package com.example.transact_ease.ui.activities.payments

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Build
import android.os.Bundle
import android.os.CountDownTimer
import android.provider.Settings
import android.util.Base64
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.airbnb.lottie.LottieAnimationView

import com.example.transact_ease.R
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.PcscProvider
import com.github.devnied.emvnfccard.parser.EmvTemplate
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import com.example.transact_ease.utils.AppConfig
import javax.crypto.spec.SecretKeySpec

class Card_Capture : AppCompatActivity(), NfcAdapter.ReaderCallback {

    private var mNfcAdapter: NfcAdapter? = null
    private val TAG = "TransactEase"
    private lateinit var tapAnimation: LottieAnimationView
    private lateinit var payment_mode: TextView
    private lateinit var amountText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_card_capture)

        payment_mode = findViewById(R.id.Payment_mode)
        amountText = findViewById(R.id.amountText)
        payment_mode.text = intent.getStringExtra("paymentMode")
        amountText.text = intent.getStringExtra("transactionAmount")

        tapAnimation = findViewById(R.id.tapAnimation)
        tapAnimation.playAnimation()

        // Countdown Timer - Starts at 2 minutes (120,000ms) and decreases every second (1,000ms)
        val timerTextView = findViewById<TextView>(R.id.timer)
        val timer = object : CountDownTimer(120000, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val minutes = (millisUntilFinished / 1000) / 60
                val seconds = (millisUntilFinished / 1000) % 60
                timerTextView.text = String.format("%02d:%02d", minutes, seconds)
            }

            override fun onFinish() {
                timerTextView.text = "00:00"
                Toast.makeText(
                    this@Card_Capture,
                    LanguageUtils.getString(this@Card_Capture, "cash_activity.timer_expired"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        timer.start()
        val NFC_PERMISSION_REQUEST_CODE = 1

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.NFC) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.NFC), NFC_PERMISSION_REQUEST_CODE)
        } else {
            // Permission already granted, proceed with NFC operations
            Toast.makeText(this, "Permission Granted already.", Toast.LENGTH_SHORT).show()
        }

        mNfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (mNfcAdapter == null) {
            Toast.makeText(this, "NFC is not available on this device", Toast.LENGTH_SHORT).show()
        } else if (!mNfcAdapter!!.isEnabled) {
            val intent = Intent(Settings.ACTION_NFC_SETTINGS)
            startActivity(intent)
        }else{
            val posIntent = Intent(this, NFC_POS::class.java)
            startActivity(posIntent)
            finish()
        }
        // Check if the device is a POS device and redirect accordingly
        if (isPosDevice()) {
            // If it's a POS device, redirect to NFC_POS activity
            val posIntent = Intent(this, NFC_POS::class.java)
            startActivity(posIntent)
            finish()
        }
    }

    override fun onResume() {
        super.onResume()
        if (!tapAnimation.isAnimating) {
            tapAnimation.playAnimation()
        }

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
                        tapAnimation.pauseAnimation()

                        if (card != null) {
                            val cardNumber = card.cardNumber ?: "Unknown"
                            val expiryDate = card.expireDate ?: "Unknown"

//                            Toast.makeText(
//                                this,
//                                "Card: $cardNumber\nExpiry: $expiryDate",
//                                Toast.LENGTH_LONG
//                            ).show()

                            Toast.makeText(this, "SmartCard detected.", Toast.LENGTH_SHORT).show()

                            Log.d(TAG, "Card Number: $cardNumber")
                            Log.d(TAG, "Expiry Date: $expiryDate")

                            val transactionAmount = intent.getStringExtra("transactionAmount") ?: "N/A"
                            Log.d(TAG, "Transaction Amount: $transactionAmount")

                            val secretKey = getSecretKeyFromConfig()
                            val iv = generateIV()
//                            val encryptedCardNumber = encryptAES256(cardNumber, secretKey, iv)
                            val encodedIV = Base64.encodeToString(iv.iv, Base64.DEFAULT)

//                            Log.d(TAG, "Encrypted Card Number : $encryptedCardNumber")

                            val intent = Intent(this@Card_Capture, PinInputScreen::class.java)
                            intent.putExtra("transactionAmount", transactionAmount)
                            intent.putExtra("instrumentNumber", cardNumber)
//                            intent.putExtra("aesIV", encodedIV)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this, "SmartCard detection failed. Please tap the card again!!", Toast.LENGTH_SHORT).show()
                            Log.d(TAG, "Card reading returned null")
                        }
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this, "SmartCard detection failed. Please tap the card again!!", Toast.LENGTH_SHORT).show()
                    }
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

    private fun isPosDevice(): Boolean {
        // Check the device's model or any other criteria that identifies it as a POS device
        // Example: Checking the manufacturer or device name
        return Build.MODEL.contains("POS", ignoreCase = true) ||
                Build.MANUFACTURER.contains("POS", ignoreCase = true)
    }

    private fun generateIV(): IvParameterSpec {
        val iv = ByteArray(16)
        java.security.SecureRandom().nextBytes(iv)
        return IvParameterSpec(iv)
    }

    private fun encryptAES256(plainText: String, key: SecretKey, iv: IvParameterSpec): String {
        try {
            val cipher = Cipher.getInstance("AES/CBC/PKCS7Padding")
            cipher.init(Cipher.ENCRYPT_MODE, key, iv)
            val encryptedBytes = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            return Base64.encodeToString(encryptedBytes, Base64.DEFAULT)
        } catch (e: Exception) {
            Log.e(TAG, "Encryption failed", e)
            throw RuntimeException("Encryption failed", e)
        }
    }

    fun getSecretKeyFromConfig(): SecretKey {
        val decodedKey = Base64.decode(AppConfig.SECRET_KEY, Base64.DEFAULT)
        return SecretKeySpec(decodedKey, 0, decodedKey.size, "AES")
    }
}