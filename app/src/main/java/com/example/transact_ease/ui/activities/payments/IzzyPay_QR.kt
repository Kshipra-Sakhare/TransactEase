package com.example.transact_ease.ui.activities.payments

import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.R
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter

class IzzyPay_QR : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_izzy_pay_qr)

        val qrImageView: ImageView = findViewById(R.id.qrCodeImage)

        val userProfile = ResponseData.getFromPreferences(this)
        val uid = userProfile?.uid

        // Merchant details
        val merchantId = "030524100000069"
        val userId=uid
        val terminalId="1943973U"
        val transactionToken=intent.getStringExtra("transactionToken")
        val transactionId=intent.getStringExtra("transactionId")
        val shopName = "Sai Petroleum"
        val amountStr = intent.getStringExtra("transactionAmount")
        val amount = amountStr?.toDoubleOrNull() ?: 0.0
        Log.d("amount","$amount")

        // Construct UPI payment URI
        val upiUri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", merchantId)
            .appendQueryParameter("pn", shopName.replace(" ", "+"))
            .appendQueryParameter("am", amount.toString())
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("uid", userId.toString())
            .appendQueryParameter("tid", terminalId)
            .appendQueryParameter("tt", transactionToken)
            .appendQueryParameter("txnid", transactionId)
            .build()
            .toString()

        // Generate and set QR Code
        val qrBitmap = generateQRCode(upiUri)
        qrImageView.setImageBitmap(qrBitmap)
    }

    private fun generateQRCode(data: String): Bitmap? {
        val writer = QRCodeWriter()
        return try {
            val bitMatrix = writer.encode(data, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bitmap.setPixel(x, y, if (bitMatrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        } catch (e: WriterException) {
            Log.e("QR", "QR generation error: ${e.message}")
            null
        }
    }
}
