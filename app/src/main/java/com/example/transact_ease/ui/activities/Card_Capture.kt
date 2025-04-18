package com.example.transact_ease.ui.activities

import android.content.Intent
import android.nfc.NfcAdapter
import android.nfc.Tag
import android.nfc.tech.IsoDep
import android.os.Bundle
import android.os.CountDownTimer
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import android.util.Log
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.airbnb.lottie.LottieAnimationView
import com.example.transact_ease.R
import com.example.transact_ease.utils.LanguageUtils
import com.example.transact_ease.utils.PcscProvider
import com.github.devnied.emvnfccard.parser.EmvTemplate
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec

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

        mNfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (mNfcAdapter == null) {
            Toast.makeText(this, "NFC is not available on this device", Toast.LENGTH_SHORT).show()
        } else if (!mNfcAdapter!!.isEnabled) {
            Toast.makeText(this, "NFC is disabled", Toast.LENGTH_SHORT).show()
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

                            Toast.makeText(
                                this,
                                "Card: $cardNumber\nExpiry: $expiryDate",
                                Toast.LENGTH_LONG
                            ).show()

                            Log.d(TAG, "Card Number: $cardNumber")
                            Log.d(TAG, "Expiry Date: $expiryDate")

                            val transactionAmount = intent.getStringExtra("transactionAmount") ?: "N/A"
                            Log.d(TAG, "Transaction Amount: $transactionAmount")

                            val secretKey = getOrCreateAESKey()
                            val iv = generateIV()
                            val encryptedCardNumber = encryptAES256(cardNumber, secretKey, iv)
                            val encodedIV = Base64.encodeToString(iv.iv, Base64.DEFAULT)

                            val intent = Intent(this@Card_Capture, PinInputScreen::class.java)
                            intent.putExtra("transactionAmount", transactionAmount)
                            intent.putExtra("instrumentNumber", cardNumber)
//                            intent.putExtra("aesIV", encodedIV)
                            startActivity(intent)
                            finish()
                        } else {
                            Toast.makeText(this, "Card reading failed. Please try again.", Toast.LENGTH_SHORT).show()
                            Log.d(TAG, "Card reading returned null")
                        }
                    }

                } catch (e: Exception) {
                    runOnUiThread {
                        Toast.makeText(this, "An error occurred while reading the card. Please try again.", Toast.LENGTH_SHORT).show()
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

    private fun getOrCreateAESKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore")
        keyStore.load(null)

        val alias = "TransactEaseAESKey"
        if (keyStore.containsAlias(alias)) {
            val entry = keyStore.getEntry(alias, null) as KeyStore.SecretKeyEntry
            return entry.secretKey
        }

        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            "AndroidKeyStore"
        )
        val keyGenParameterSpec = KeyGenParameterSpec.Builder(
            alias,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_CBC)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_PKCS7)
            .setKeySize(256)
            .build()

        keyGenerator.init(keyGenParameterSpec)
        return keyGenerator.generateKey()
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
}
