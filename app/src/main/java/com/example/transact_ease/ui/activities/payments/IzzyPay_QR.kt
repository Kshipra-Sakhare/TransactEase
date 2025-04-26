package com.example.transact_ease.ui.activities.payments

import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter

class IzzyPay_QR : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_izzy_pay_qr)

        val qrImageView: ImageView = findViewById(R.id.qrCodeImage)


        // Merchant details
        val merchantId = "030524100000069"
        val userId=""
        val terminalId="1943973U"
        val transactionToken=""
        val transactionId=""
        val shopName = "Sai Petroleum"
        val amountStr = intent.getStringExtra("Amount")
        val amount = amountStr?.toDoubleOrNull() ?: 0.0
        Log.d("amount", "$amount")

        // Construct UPI payment URI
        val upiUri = "upi://pay?pa=$merchantId&pn=${shopName.replace(" ", "+")}&am=$amount&cu=INR"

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
