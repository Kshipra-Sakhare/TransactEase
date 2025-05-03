package com.example.transact_ease.ui.activities.payments

import android.app.Activity
import android.content.Context
import android.nfc.NfcAdapter
import android.os.Bundle
import android.text.method.ScrollingMovementMethod
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import com.example.transact_ease.R
import com.pos.device.SDKException
import com.pos.device.SDKManager
import com.pos.device.SDKManagerCallback
import com.pos.device.picc.MifareClassic
import com.pos.device.picc.MifareDesfire
import com.pos.device.picc.PiccReader
import com.pos.device.picc.PiccReaderCallback
import java.util.Locale

class NFC_POS : androidx.appcompat.app.AppCompatActivity(), SDKManagerCallback {

    private var bt_read: Button? = null
    private var tv_disp: TextView? = null

    // Mifare card block index
    private val card_block_no = 2
    private val balance_block_no = 10

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = this
        Log.d("TransactEase", "onCreate: Initializing NFC_POS activity")

        // SDK initialization
        try {
            Log.d("TransactEase", "Initializing SDKManager")
            SDKManager.init(applicationContext, this)
            Log.d("TransactEase", "SDKManager initialized successfully")
        } catch (e: Exception) {
            Log.e("TransactEase", "SDK initialization failed: ", e)
        }

        val nfcAdapter = NfcAdapter.getDefaultAdapter(this)
        if (nfcAdapter == null || !nfcAdapter.isEnabled) {
            Log.e("TransactEase", "NFC is not available or enabled")
            Toast.makeText(this, "NFC is not available or enabled", Toast.LENGTH_LONG).show()
            return
        }

        // Initialize the PiccReader
        try {
            val piccReader = PiccReader.getInstance()
            Log.d("TransactEase", "PiccReader initialized successfully")
        } catch (e: Exception) {
            Log.e("TransactEase", "Failed to initialize PiccReader", e)
            Toast.makeText(this, "NFC reader initialization failed", Toast.LENGTH_LONG).show()
        }

        setContentView(R.layout.activity_nfc_pos)

        bt_read = findViewById(R.id.bt_readcard)
        bt_read?.setOnClickListener(listener)

        tv_disp = findViewById(R.id.tv_disp)
        tv_disp?.movementMethod = ScrollingMovementMethod.getInstance()

        hideKeyboard(this)
    }

    private val listener = View.OnClickListener { v ->
        when (v.id) {
            R.id.bt_readcard -> {
                Log.d("TransactEase", "Read Card button clicked")
                try {
                    PiccReader.getInstance().reset()
                    PiccReader.getInstance().startSearchCard(60 * 1000, piccReaderCallback)
                    Log.d("TransactEase", "Started searching for NFC cards")
                } catch (e: SDKException) {
                    Log.e("TransactEase", "Error reading card: ${e.message}", e)
                    Toast.makeText(this, "Error reading card: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
            else -> {}
        }
    }

    private val piccReaderCallback = PiccReaderCallback { result, cardType ->
        if (result == PiccReaderCallback.SUCCESS) {
            Log.d("TransactEase", "Card found: $cardType")

            when (cardType) {
                PiccReader.MIFARE_ONE_S50, PiccReader.MIFARE_ONE_S70 -> {
                    Log.d("TransactEase", "Mifare Classic card detected")
                    handleMifareClassicCard()
                }
                PiccReader.MIFARE_DESFIRE -> {
                    Log.d("TransactEase", "Mifare Desfire card detected")
                    handleMifareDesfireCard()
                }
                else -> {
                    Log.e("TransactEase", "Unsupported card type: $cardType")
                }
            }
        }
    }

    private fun handleMifareClassicCard() {
        try {
            Log.d("TransactEase", "Connecting to Mifare Classic card")
            val mifareClassic = MifareClassic.connect()
            if (mifareClassic != null) {
                Log.d("TransactEase", "Mifare Classic connected successfully")
                val uid = mifareClassic.uid
                Log.d("TransactEase", "UID=" + byte2hex(uid) + " length=" + uid.size)

                val uid_param = ByteArray(4)
                val key = byteArrayOf(
                    0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(), 0xFF.toByte(),
                    0xFF.toByte(), 0xFF.toByte()
                )

                if (uid.size == 4) {
                    System.arraycopy(uid, 0, uid_param, 0, 4)
                } else {
                    System.arraycopy(uid, 3, uid_param, 0, 4)
                }

                Log.d("TransactEase", "UID param: " + byte2hex(uid_param))
                Log.d("TransactEase", "Authentication with key: " + byte2hex(key))

                val isauth = mifareClassic.authenticate(card_block_no, 'A'.code, key, uid_param)
                Log.d("TransactEase", "Authentication result: $isauth")

                val card_no = mifareClassic.readBlock(card_block_no)
                Log.d("TransactEase", "Card block: " + byte2hex(card_no))
                refreshLogView("Card No :" + byte2hex(card_no))

                mifareClassic.authenticate(balance_block_no, 'A'.code, key, uid_param)
                val balance = mifareClassic.getValue(balance_block_no)
                Log.d("TransactEase", "Balance: $balance")
                refreshLogView("Balance: $balance")
            }
        } catch (e: SDKException) {
            Log.e("TransactEase", "Error reading Mifare Classic card: ${e.message}", e)
            Toast.makeText(this, "Error reading Mifare Classic card: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun handleMifareDesfireCard() {
        try {
            Log.d("TransactEase", "Connecting to Mifare Desfire card")
            val desfire = MifareDesfire.connect()
            Log.d("TransactEase", "Desfire card UID: " + byte2hex(desfire.uid))

            val keyNo = 0
            val key = ByteArray(16)

            var authRet = desfire.authenticate(keyNo, key)
            Log.d("TransactEase", "Authentication result: $authRet")

            val ret = desfire.selectApplication(byteArrayOf(0x02, 0x00, 0x00))
            Log.d("TransactEase", "Application selection result: $ret")

            val appIds = desfire.applicationIds
            appIds?.forEach {
                Log.d("TransactEase", "AppId: " + byte2hex(it))
            }

            val fileNo = 0x00
            val comm_set = 0x00 // plain
            val offset = 0x00

            authRet = desfire.authenticate(keyNo, key)
            Log.d("TransactEase", "Authenticate before read: $authRet")

            val outData2 = desfire.readData(fileNo, comm_set, offset, 16)
            Log.d("TransactEase", "Read data: " + byte2hex(outData2))
            refreshLogView("Card No =" + byte2hex(outData2))

            val amountNo = 0x01
            val amount = desfire.getValue(amountNo, comm_set)
            refreshLogView("Balance: $amount")
            Log.d("TransactEase", "Balance: $amount")
        } catch (e: SDKException) {
            Log.e("TransactEase", "Error reading Mifare Desfire card: ${e.message}", e)
            Toast.makeText(this, "Error reading Mifare Desfire card: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun refreshLogView(msg: String) {
        val Findex = msg.indexOf('F')
        val removef = if (Findex > 0) msg.substring(0, Findex) else msg
        tv_disp?.append("\n$removef")
        val offset = tv_disp!!.lineCount * tv_disp!!.lineHeight
        if (offset > tv_disp!!.height) {
            tv_disp!!.scrollTo(0, offset - tv_disp!!.height)
        }
        Log.d("TransactEase", "Log view updated with message: $msg")
    }

    override fun onFinish() {
        Log.d("TransactEase", "onFinish: Cleaning up resources")
    }

    companion object {
        private var mContext: Context? = null
        private const val TAG = "TransactEase"

        fun byte2hex(bs: ByteArray?): String? {
            return if (bs != null && bs.isNotEmpty()) byte2hex(bs, 0, bs.size) else null
        }

        fun byte2hex(bs: ByteArray, off: Int, length: Int): String {
            require(!(bs.size <= off || bs.size < off + length))
            val sb = StringBuilder(length * 2)
            byte2hexAppend(bs, off, length, sb)
            return sb.toString().uppercase(Locale.getDefault())
        }

        private fun byte2hexAppend(
            bs: ByteArray, off: Int, length: Int,
            sb: StringBuilder
        ) {
            require(!(bs.size <= off || bs.size < off + length))
            sb.ensureCapacity(sb.length + length * 2)
            for (i in off until off + length) {
                sb.append(Character.forDigit(bs[i].toInt() ushr 4 and 0xf, 16))
                sb.append(Character.forDigit(bs[i].toInt() and 0xf, 16))
            }
        }

        fun hideKeyboard(context: Activity) {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(context.window.decorView.windowToken, 0)
            Log.d("TransactEase", "Keyboard hidden")
        }
    }
}
