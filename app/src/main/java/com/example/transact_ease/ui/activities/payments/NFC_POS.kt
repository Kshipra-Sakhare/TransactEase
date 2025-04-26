package com.example.transact_ease.ui.activities.payments

import android.app.Activity
import android.content.Context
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
import com.pos.device.picc.MifareDesfire.DesfireAppInfo
import com.pos.device.picc.MifareDesfire.DesfireStdBackupfileInfo
import com.pos.device.picc.MifareDesfire.DesfireValueFileInfo
import com.pos.device.picc.PiccReader
import com.pos.device.picc.PiccReaderCallback
import java.util.Locale

class NFC_POS : androidx.appcompat.app.AppCompatActivity(), SDKManagerCallback {
    private var bt_read: Button? = null
    private var bt_write: Button? = null
    private var bt_sale: Button? = null
    private var bt_topup: Button? = null
    private var bt_stop: Button? = null
    private var amount_sale: EditText? = null
    private var amount_topup: EditText? = null
    private var amount_write: EditText? = null
    private var cardno_write: EditText? = null
    private var tv_disp: TextView? = null

    //mifare card block index
    private val card_block_no = 2
    private val balance_block_no = 10
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mContext = this
        SDKManager.init(getApplicationContext(), this)
        setContentView(R.layout.activity_nfc_pos)

        bt_read = findViewById(R.id.bt_readcard) as Button?
        bt_read!!.setOnClickListener(listener)

        bt_write = findViewById(R.id.bt_writecard) as Button?
        bt_write!!.setOnClickListener(listener)

        bt_sale = findViewById(R.id.bt_sale) as Button?
        bt_sale!!.setOnClickListener(listener)

        bt_topup = findViewById(R.id.bt_topup) as Button?
        bt_topup!!.setOnClickListener(listener)

        bt_stop = findViewById(R.id.bt_stopcard) as Button?
        bt_stop!!.setOnClickListener(listener)

        amount_sale = findViewById(R.id.Edit_Sale_Amount) as EditText?
        amount_topup = findViewById(R.id.Edit_Topup_Amount) as EditText?
        cardno_write = findViewById(R.id.Edit_Write_CardNo) as EditText?
        amount_write = findViewById(R.id.Edit_Write_Amount) as EditText?
        tv_disp = findViewById(R.id.tv_disp) as TextView?
        tv_disp!!.movementMethod = ScrollingMovementMethod.getInstance()

        hideKeyboard(this@NFC_POS)
    }

    private val listener = View.OnClickListener { v ->
        when (v.id) {
            R.id.bt_readcard -> try {
                PiccReader.getInstance().reset()
                PiccReader.getInstance().startSearchCard(60 * 1000, piccReaderCallback)
            } catch (e: SDKException) {
                e.printStackTrace()
            }

            R.id.bt_sale -> {
                hideKeyboard(this@NFC_POS)
                if (amount_sale!!.text.toString().length <= 0) {
                    Toast.makeText(
                        mContext,
                        getString(R.string.error_amount_is_null),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    try {
                        PiccReader.getInstance().reset()
                        PiccReader.getInstance()
                            .startSearchCard(60 * 1000, piccReaderCallback_SaleCard)
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                }
            }

            R.id.bt_topup -> {
                hideKeyboard(this@NFC_POS)
                if (amount_topup!!.text.toString().length <= 0) {
                    Toast.makeText(
                        mContext,
                        getString(R.string.error_amount_is_null),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    try {
                        PiccReader.getInstance().reset()
                        PiccReader.getInstance()
                            .startSearchCard(60 * 1000, piccReaderCallback_TopupCard)
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                }
            }

            R.id.bt_writecard -> {
                hideKeyboard(this@NFC_POS)
                if (amount_write!!.text.toString().length <= 0) {
                    Toast.makeText(
                        mContext,
                        getString(R.string.error_amount_is_null),
                        Toast.LENGTH_SHORT
                    ).show()
                } else if (cardno_write!!.text.toString().length <= 0) {
                    Toast.makeText(
                        mContext,
                        getString(R.string.error_cardno_is_null),
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    try {
                        PiccReader.getInstance().reset()
                        PiccReader.getInstance()
                            .startSearchCard(60 * 1000, piccReaderCallback_WriteCard)
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                }
            }

            R.id.bt_stopcard -> StopPicc()
            else -> {}
        }
    }

    fun StopPicc() {
        PiccReader.getInstance().stopSearchCard()
        tv_disp!!.text = ""
    }

    var piccReaderCallback: PiccReaderCallback =
        PiccReaderCallback { result, cardType ->
            if (result == PiccReaderCallback.SUCCESS) {
                Log.e(TAG, "The card searched is $cardType")
                if ((cardType == PiccReader.MIFARE_ONE_S50) || (cardType == PiccReader.MIFARE_ONE_S70)) { //Mifare Card
                    try {
                        val mifareClassic = MifareClassic.connect()
                        if (mifareClassic != null) {
                            Log.e(TAG, "Mifare Classic connact success!")
                            val uid = mifareClassic.uid
                            Log.e(TAG, "UID=" + byte2hex(uid) + "   length=" + uid.size)

                            val uid_param = ByteArray(4)
                            val key = byteArrayOf(
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte()
                            )
                            if (uid.size == 4) {
                                System.arraycopy(uid, 0, uid_param, 0, 4)
                            } else System.arraycopy(uid, 3, uid_param, 0, 4)
                            Log.e(
                                TAG,
                                "uid_param=" + byte2hex(uid_param) + "  length=" + uid_param.size
                            )
                            Log.e(TAG, "key=" + byte2hex(key) + "  length=" + key.size)
                            //read card number and balance block
                            val isauth = mifareClassic.authenticate(
                                card_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            Log.e(TAG, "authenticate=$isauth")
                            val card_no = mifareClassic.readBlock(card_block_no)
                            Log.e(TAG, "card no block=" + byte2hex(card_no))
                            refreshLogView("Card No :" + byte2hex(card_no))
                            mifareClassic.authenticate(
                                balance_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val balance = mifareClassic.getValue(balance_block_no)
                            refreshLogView("balance :$balance")
                        }
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                } else if (cardType == PiccReader.MIFARE_DESFIRE) {
                    Log.e(TAG, "SAK====>" + PiccReader.getInstance().sak)
                    try {
                        val desfire = MifareDesfire.connect()
                        Log.e(TAG, "UID====>" + byte2hex(desfire.uid))

                        val keyNo = 0
                        val key = ByteArray(16)
                        var authRet = desfire.authenticate(keyNo, key)
                        Log.e(TAG, "authRet=$authRet")
                        val ret =
                            desfire.selectApplication(byteArrayOf(0x02, 0x00, 0x00))
                        Log.e(
                            TAG,
                            "selectApplication: ret=$ret"
                        )
                        val appIds = desfire.applicationIds
                        var appIdsSize = 0
                        if (appIds != null) appIdsSize = appIds.size
                        Log.e(
                            TAG,
                            "getApplicationIds,appIdsSize:$appIdsSize"
                        )
                        if (appIds != null && appIdsSize > 0) {
                            for (appid in appIds) {
                                Log.e(TAG, "appId:" + byte2hex(appid))
                            }
                        }
                        val fileNo = 0x00
                        val comm_set = 0x00 // plain
                        val offset = 0x00
                        authRet = desfire.authenticate(keyNo, key)
                        Log.e(
                            TAG,
                            "authenticate before read: ret=$authRet"
                        )
                        val outData2 = desfire.readData(fileNo, comm_set, offset, 16)
                        Log.e(TAG, "readData: outData=" + byte2hex(outData2))
                        refreshLogView("Card No =" + byte2hex(outData2))
                        val amountNo = 0x01
                        val amount = desfire.getValue(amountNo, comm_set)
                        refreshLogView("Balance =$amount")
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                }
            }
        }
    var piccReaderCallback_WriteCard: PiccReaderCallback =
        PiccReaderCallback { result, cardType ->
            if (result == PiccReaderCallback.SUCCESS) {
                Log.e(TAG, "The card searched is $cardType")
                if ((cardType == PiccReader.MIFARE_ONE_S50) || (cardType == PiccReader.MIFARE_ONE_S70)) { //Mifare Card
                    try {
                        val mifareClassic = MifareClassic.connect()
                        if (mifareClassic != null) {
                            Log.e(TAG, "Mifare Classic connact success!")
                            val uid = mifareClassic.uid
                            Log.e(TAG, "UID=" + byte2hex(uid) + "   length=" + uid.size)
                            val uid_param = ByteArray(4)
                            val key = byteArrayOf(
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte()
                            )
                            if (uid.size == 4) {
                                System.arraycopy(uid, 0, uid_param, 0, 4)
                            } else System.arraycopy(uid, 3, uid_param, 0, 4)
                            Log.e(
                                TAG,
                                "uid_param=" + byte2hex(uid_param) + "  length=" + uid_param.size
                            )
                            Log.e(TAG, "key=" + byte2hex(key) + "  length=" + key.size)
                            //read card number and balance block
                            val resu = mifareClassic.authenticate(
                                card_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            Log.e(TAG, "resu=$resu")
                            val card_no = mifareClassic.readBlock(card_block_no)
                            Log.e(TAG, "card no block=" + byte2hex(card_no))
                            refreshLogView("Old Card Number :" + byte2hex(card_no))
                            mifareClassic.authenticate(
                                balance_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val balance_block = 0 //mifareClassic.getValue(balance_block_no);
                            Log.e(
                                TAG,
                                "Old balance block=$balance_block"
                            )
                            refreshLogView("Old Card Balance :$balance_block")
                            //write card number and balance block
                            val newcardno = cardno_write!!.text.toString()
                            val paddingcardno = if (newcardno.length < 32) {
                                padright(newcardno, 32, 'F')
                            } else newcardno

                            val new_card_no = hex2byte(
                                paddingcardno!!
                            )
                            mifareClassic.authenticate(
                                card_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            mifareClassic.writeBlock(card_block_no, new_card_no)
                            val balance = parseInt(amount_write!!.text.toString())
                            mifareClassic.authenticate(
                                balance_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            mifareClassic.setValue(balance_block_no, balance)

                            mifareClassic.authenticate(
                                card_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val new_card_no_read = mifareClassic.readBlock(card_block_no)
                            refreshLogView("New Card Number :" + byte2hex(new_card_no_read))
                            mifareClassic.authenticate(
                                balance_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val new_balance = mifareClassic.getValue(balance_block_no)
                            Log.e(
                                TAG,
                                "New balance block=$new_balance"
                            )
                            refreshLogView("New Card Balance :$new_balance")
                        }
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                } else if (cardType == PiccReader.MIFARE_DESFIRE) {
                    Log.e(TAG, "SAK====>" + PiccReader.getInstance().sak)
                    try {
                        val desfire = MifareDesfire.connect()
                        Log.e(TAG, "UID====>" + byte2hex(desfire.uid))

                        val keyNo = 0
                        val key = ByteArray(16)
                        var authRet = desfire.authenticate(keyNo, key)
                        Log.e(TAG, "authRet=$authRet")
                        var ret = desfire.formatPicc()
                        Log.e(TAG, "formatPicc,ret=$ret")

                        val version = desfire.desfireVersion
                        Log.e(TAG, "getDesfireVersion:$version")

                        val appInfo = DesfireAppInfo()
                        appInfo.AID = byteArrayOf(0x02, 0x00, 0x00) // set AID num
                        appInfo.numberOfKey = 0x03 // set key num
                        appInfo.masterKeySetting = 0x0f // set master key setting
                        appInfo.cryptoMode = 0x00 // CryptoMode: 0x00:des, 0x01:3DES, 0x02:AES
                        appInfo.IsSupFID = true
                        appInfo.IsSupISOFID = true
                        appInfo.ISOFID = byteArrayOf(0x02, 0x00)
                        appInfo.DFName = "app1".toByteArray()
                        ret = desfire.createApplication(appInfo)
                        Log.e(TAG, "createApplication,ret=$ret")

                        ret = desfire.selectApplication(byteArrayOf(0x02, 0x00, 0x00))
                        Log.e(
                            TAG,
                            "selectApplication: ret=$ret"
                        )

                        authRet = desfire.authenticate(keyNo, key)
                        Log.e(
                            TAG,
                            "authenticate before change key settings: ret=$authRet"
                        )

                        val keySetting = 0x1f
                        ret = desfire.changeKeySettings(keySetting)
                        Log.e(TAG, "changeKeySettings,ret=$ret")

                        val settings = desfire.keySettings
                        if (settings != null) {
                            Log.e(
                                TAG,
                                "getKeySettings,key_setting=" + settings[0] + ";max_key_num=" + settings[1]
                            )
                        }

                        val fileNo = 0x00
                        val fileInfo = DesfireStdBackupfileInfo()
                        fileInfo.FlgISOFileID = 0x01
                        fileInfo.ISOFileID = byteArrayOf(0x03, 0x00)
                        fileInfo.communicationSettings = 0x00 // Plain
                        fileInfo.readAccessRightKeyNo = 0x00
                        fileInfo.writeAccessRightKeyNo = 0x00
                        fileInfo.readAndWriteAccessRightKeyNo = 0x00
                        fileInfo.changeAccessRightKeyNo = 0x00
                        fileInfo.fileSize = 0x100 // 256 bytes
                        ret = desfire.createStdDatafile(fileNo, fileInfo)
                        Log.e(TAG, "createStdDatafile,ret=$ret")

                        val fids = desfire.fiDs
                        Log.e(TAG, "getFIDs,fids:" + byte2hex(fids))

                        authRet = desfire.authenticate(keyNo, key)
                        Log.e(
                            TAG,
                            "authenticate before write: ret=$authRet"
                        )

                        // write file
                        val comm_set = 0x00 // plain
                        val offset = 0x00
                        val card_no = padright(cardno_write!!.text.toString(), 32, 'F')

                        val dataIn = hex2byte(card_no!!)

                        desfire.writeData(fileNo, comm_set, offset, dataIn)
                        Log.e(TAG, "writeData: ret=$ret")

                        val amountNo = 0x01
                        val amountInfo = DesfireValueFileInfo()
                        amountInfo.lowerimit = 0
                        amountInfo.upperimit = 999999999
                        amountInfo.initValue = parseInt(amount_write!!.text.toString())
                        amountInfo.limitedCreditEnabled = 0x00
                        amountInfo.communicationSettings = 0x00 // Plain
                        amountInfo.readAccessRightKeyNo = 0x00
                        amountInfo.writeAccessRightKeyNo = 0x00
                        amountInfo.readAndWriteAccessRightKeyNo = 0x00
                        amountInfo.changeAccessRightKeyNo = 0x00
                        ret = desfire.createValueFile(amountNo, amountInfo)
                        Log.e(TAG, "createValueFile,ret=$ret")
                        //read
                        authRet = desfire.authenticate(keyNo, key)
                        Log.e(
                            TAG,
                            "authenticate before read: ret=$authRet"
                        )

                        val outData = desfire.readData(fileNo, comm_set, offset, 16)
                        Log.e(TAG, "readData: outData=" + byte2hex(outData))
                        refreshLogView("New Card No =" + byte2hex(outData))
                        authRet = desfire.authenticate(keyNo, key)
                        Log.e(
                            TAG,
                            "authenticate before read: ret=$authRet"
                        )
                        val amount = desfire.getValue(amountNo, comm_set)
                        Log.e(TAG, "readData: outData=$amount")
                        refreshLogView("New Balance =$amount")
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                }
            }
        }
    var piccReaderCallback_SaleCard: PiccReaderCallback =
        PiccReaderCallback { result, cardType ->
            if (result == PiccReaderCallback.SUCCESS) {
                Log.e(TAG, "The card searched is $cardType")
                if ((cardType == PiccReader.MIFARE_ONE_S50) || (cardType == PiccReader.MIFARE_ONE_S70)) { //Mifare Card
                    try {
                        val mifareClassic = MifareClassic.connect()
                        if (mifareClassic != null) {
                            Log.e(TAG, "Mifare Classic connact success!")
                            val uid = mifareClassic.uid
                            Log.e(TAG, "UID=" + byte2hex(uid) + "   length=" + uid.size)
                            val uid_param = ByteArray(4)
                            val key = byteArrayOf(
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte()
                            )
                            if (uid.size == 4) {
                                System.arraycopy(uid, 0, uid_param, 0, 4)
                            } else System.arraycopy(uid, 3, uid_param, 0, 4)
                            Log.e(
                                TAG,
                                "uid_param=" + byte2hex(uid_param) + "  length=" + uid_param.size
                            )
                            Log.e(TAG, "key=" + byte2hex(key) + "  length=" + key.size)
                            //read card number and balance block
                            mifareClassic.authenticate(
                                card_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val card_no = mifareClassic.readBlock(card_block_no)
                            Log.e(TAG, "card no block=" + byte2hex(card_no))
                            refreshLogView("Old Card Number :" + byte2hex(card_no))
                            mifareClassic.authenticate(
                                balance_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val balance_block = mifareClassic.getValue(balance_block_no)
                            Log.e(
                                TAG,
                                "Old balance block=$balance_block"
                            )
                            refreshLogView("Old Card Balance :$balance_block")
                            val balance = parseInt(amount_sale!!.text.toString())
                            if (balance > balance_block) {
                                refreshLogView("Balance Not Enough !!!!")
                            } else {
                                mifareClassic.authenticate(
                                    balance_block_no,
                                    'A'.code,
                                    key,
                                    uid_param
                                ) //key type maybe 'A' or 'B'
                                mifareClassic.decrement(balance_block_no, balance)
                                mifareClassic.transfer(balance_block_no)
                                mifareClassic.authenticate(
                                    balance_block_no,
                                    'A'.code,
                                    key,
                                    uid_param
                                ) //key type maybe 'A' or 'B'
                                val balance_block_new = mifareClassic.getValue(balance_block_no)
                                refreshLogView("New Card Balance :$balance_block_new")
                            }
                        }
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                } else if (cardType == PiccReader.MIFARE_DESFIRE) {
                    Log.e(TAG, "SAK====>" + PiccReader.getInstance().sak)
                    try {
                        val desfire = MifareDesfire.connect()
                        Log.e(TAG, "UID====>" + byte2hex(desfire.uid))

                        val keyNo = 0
                        val key = ByteArray(16)
                        var authRet = desfire.authenticate(keyNo, key)
                        Log.e(TAG, "authRet=$authRet")
                        val ret =
                            desfire.selectApplication(byteArrayOf(0x02, 0x00, 0x00))
                        Log.e(
                            TAG,
                            "selectApplication: ret=$ret"
                        )
                        val appIds = desfire.applicationIds
                        var appIdsSize = 0
                        if (appIds != null) appIdsSize = appIds.size
                        Log.e(
                            TAG,
                            "getApplicationIds,appIdsSize:$appIdsSize"
                        )
                        if (appIds != null && appIdsSize > 0) {
                            for (appid in appIds) {
                                Log.e(TAG, "appId:" + byte2hex(appid))
                            }
                        }
                        val fileNo = 0x00
                        val comm_set = 0x00 // plain
                        val offset = 0x00
                        authRet = desfire.authenticate(keyNo, key)
                        Log.e(
                            TAG,
                            "authenticate before read: ret=$authRet"
                        )
                        val outData2 = desfire.readData(fileNo, comm_set, offset, 16)
                        Log.e(TAG, "readData: outData=" + byte2hex(outData2))
                        refreshLogView("Card No =" + byte2hex(outData2))
                        val amountNo = 0x01
                        val balance = desfire.getValue(amountNo, comm_set)
                        refreshLogView("Old Balance =$balance")

                        val saleamount = parseInt(amount_sale!!.text.toString())
                        if (saleamount > balance) {
                            refreshLogView("Balance Not Enough !!!!")
                        } else {
                            authRet = desfire.authenticate(keyNo, key)
                            Log.e(
                                TAG,
                                "authenticate before read: ret=$authRet"
                            )
                            var debitresult = desfire.debit(amountNo, comm_set, saleamount)
                            Log.e(TAG, "debit=$debitresult")
                            debitresult = desfire.commitTransaction()
                            Log.e(
                                TAG,
                                "commitTransaction=$debitresult"
                            )
                            authRet = desfire.authenticate(keyNo, key)
                            Log.e(
                                TAG,
                                "authenticate before read: ret=$authRet"
                            )
                            val amount = desfire.getValue(amountNo, comm_set)
                            Log.e(
                                TAG,
                                "readData: outData=$amount"
                            )
                            refreshLogView("New Balance =$amount")
                        }
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                }
            }
        }
    var piccReaderCallback_TopupCard: PiccReaderCallback =
        PiccReaderCallback { result, cardType ->
            if (result == PiccReaderCallback.SUCCESS) {
                Log.e(TAG, "The card searched is $cardType")
                if ((cardType == PiccReader.MIFARE_ONE_S50) || (cardType == PiccReader.MIFARE_ONE_S70)) { //Mifare Card
                    try {
                        val mifareClassic = MifareClassic.connect()
                        if (mifareClassic != null) {
                            Log.e(TAG, "Mifare Classic connact success!")
                            val uid = mifareClassic.uid
                            Log.e(TAG, "UID=" + byte2hex(uid) + "   length=" + uid.size)
                            val uid_param = ByteArray(4)
                            val key = byteArrayOf(
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte(),
                                0xFF.toByte()
                            )
                            if (uid.size == 4) {
                                System.arraycopy(uid, 0, uid_param, 0, 4)
                            } else System.arraycopy(uid, 3, uid_param, 0, 4)
                            Log.e(
                                TAG,
                                "uid_param=" + byte2hex(uid_param) + "  length=" + uid_param.size
                            )
                            Log.e(TAG, "key=" + byte2hex(key) + "  length=" + key.size)
                            //read card number and balance block
                            mifareClassic.authenticate(
                                card_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val card_no = mifareClassic.readBlock(card_block_no)
                            Log.e(TAG, "card no block=" + byte2hex(card_no))
                            refreshLogView("Old Card Number :" + byte2hex(card_no))
                            mifareClassic.authenticate(
                                balance_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val balance_block = mifareClassic.getValue(balance_block_no)
                            Log.e(
                                TAG,
                                "Old balance block=$balance_block"
                            )
                            refreshLogView("Old Card Balance :$balance_block")

                            //write card number and balance block
                            val balance = parseInt(amount_topup!!.text.toString())
                            mifareClassic.authenticate(
                                balance_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            mifareClassic.increment(balance_block_no, balance)
                            mifareClassic.transfer(balance_block_no)
                            mifareClassic.authenticate(
                                balance_block_no,
                                'A'.code,
                                key,
                                uid_param
                            ) //key type maybe 'A' or 'B'
                            val balance_block_new = mifareClassic.getValue(balance_block_no)
                            refreshLogView("New Card Balance :$balance_block_new")
                        }
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                } else if (cardType == PiccReader.MIFARE_DESFIRE) {
                    Log.e(TAG, "SAK====>" + PiccReader.getInstance().sak)
                    try {
                        val desfire = MifareDesfire.connect()
                        Log.e(TAG, "UID====>" + byte2hex(desfire.uid))

                        val keyNo = 0
                        val key = ByteArray(16)
                        var authRet = desfire.authenticate(keyNo, key)
                        Log.e(TAG, "authRet=$authRet")
                        val ret =
                            desfire.selectApplication(byteArrayOf(0x02, 0x00, 0x00))
                        Log.e(
                            TAG,
                            "selectApplication: ret=$ret"
                        )
                        val appIds = desfire.applicationIds
                        var appIdsSize = 0
                        if (appIds != null) appIdsSize = appIds.size
                        Log.e(
                            TAG,
                            "getApplicationIds,appIdsSize:$appIdsSize"
                        )
                        if (appIds != null && appIdsSize > 0) {
                            for (appid in appIds) {
                                Log.e(TAG, "appId:" + byte2hex(appid))
                            }
                        }

                        val fileNo = 0x00

                        val comm_set = 0x00 // plain
                        val offset = 0x00
                        authRet = desfire.authenticate(keyNo, key)
                        Log.e(
                            TAG,
                            "authenticate before read: ret=$authRet"
                        )
                        val outData2 = desfire.readData(fileNo, comm_set, offset, 16)
                        Log.e(TAG, "readData: outData=" + byte2hex(outData2))
                        refreshLogView("Card No =" + byte2hex(outData2))
                        val amountNo = 0x01
                        val balance = desfire.getValue(amountNo, comm_set)
                        refreshLogView("Old Balance =$balance")

                        val saleamount = parseInt(amount_topup!!.text.toString())
                        if ((saleamount + balance) > 999999999) {
                            refreshLogView("Max Amount  Overlimit !!!!")
                        } else {
                            authRet = desfire.authenticate(keyNo, key)
                            Log.e(
                                TAG,
                                "authenticate before read: ret=$authRet"
                            )
                            var debitresult = desfire.credit(amountNo, comm_set, saleamount)
                            Log.e(TAG, "debit=$debitresult")
                            debitresult = desfire.commitTransaction()
                            Log.e(
                                TAG,
                                "commitTransaction=$debitresult"
                            )
                            authRet = desfire.authenticate(keyNo, key)
                            Log.e(
                                TAG,
                                "authenticate before read: ret=$authRet"
                            )
                            val amount = desfire.getValue(amountNo, comm_set)
                            Log.e(
                                TAG,
                                "readData: outData=$amount"
                            )
                            refreshLogView("New Balance =$amount")
                        }
                    } catch (e: SDKException) {
                        e.printStackTrace()
                    }
                }
            }
        }

    fun refreshLogView(msg: String) {
        val Findex = msg.indexOf('F')
        val removef = if (Findex > 0) msg.substring(0, Findex)
        else msg
        tv_disp!!.append(
            """
                
                $removef
                """.trimIndent()
        )
        val offset = tv_disp!!.lineCount * tv_disp!!.lineHeight
        if (offset > tv_disp!!.height) {
            tv_disp!!.scrollTo(0, offset - tv_disp!!.height)
        }
    }

    fun showTvDisp(displine: String) {
        val oldmsg = tv_disp!!.text.toString()
        tv_disp!!.text = """
            $oldmsg
            $displine
            """.trimIndent()
    }

    override fun onFinish() {
    }

    companion object {
        private var mContext: Context? = null
        private const val TAG = "NFCTEST"
        fun byte2hex(bs: ByteArray?): String? {
            return if (bs != null && bs.size > 0) byte2hex(bs, 0, bs.size)
            else null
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
            for (i in off..<off + length) {
                sb.append(Character.forDigit(bs[i].toInt() ushr 4 and 0xf, 16))
                sb.append(Character.forDigit(bs[i].toInt() and 0xf, 16))
            }
        }

        fun padright(strInput: String?, len: Int, c: Char): String? {
            var strInput = strInput
            if (strInput == null || len <= 0) return null
            strInput = strInput.trim { it <= ' ' }
            val stringBuilder = StringBuilder(len)
            var fill = len - strInput.length
            stringBuilder.append(strInput)
            while (fill-- > 0) {
                stringBuilder.append(c)
            }
            return stringBuilder.toString().substring(0, len)
        }

        fun hex2byte(s: String): ByteArray {
            return if (s.length % 2 == 0) {
                hex2byte(s.toByteArray(), 0, s.length shr 1)
            } else {
                // Padding left zero to make it even size #Bug raised by tommy
                hex2byte("0$s")
            }
        }

        fun hex2byte(b: ByteArray, offset: Int, len: Int): ByteArray {
            val d = ByteArray(len)
            for (i in 0..<len * 2) {
                // Buginfo when i oddness then this line won't be work
                // but in the for judge i>0 & i++ so i absolutely won't be oddness
                val shift = (if (i % 2 == 1) 0 else 4)
                d[i shr 1] =
                    (d[i shr 1].toInt() or (Char(b[offset + i].toUShort()).digitToIntOrNull(16)
                        ?: -1 shl shift)).toByte()
            }
            return d
        }

        @JvmOverloads
        @Throws(NumberFormatException::class)
        fun parseInt(s: String, radix: Int = 10): Int {
            val length = s.length
            if (length > 9) throw NumberFormatException("Number can have maximum 9 digits")
            var result: Int
            var index = 0
            var digit = s[index++].digitToIntOrNull(radix) ?: -1
            if (digit == -1) throw NumberFormatException("String contains non-digit")
            result = digit
            while (index < length) {
                result *= radix
                digit = s[index++].digitToIntOrNull(radix) ?: -1
                if (digit == -1) throw NumberFormatException("String contains non-digit")
                result += digit
            }
            return result
        }

        fun hideKeyboard(context: Activity) {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            // 隐藏软键盘
            imm.hideSoftInputFromWindow(context.window.decorView.windowToken, 0)
        }
    }
}