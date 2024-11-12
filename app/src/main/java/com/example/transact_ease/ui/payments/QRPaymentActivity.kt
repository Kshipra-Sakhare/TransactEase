package com.example.transact_ease.ui.payments

import android.graphics.Bitmap
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.R
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter



class QRPaymentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_qrpayment2)

        val imageViewQR = findViewById<ImageView>(R.id.imageViewQR)
        val amount = findViewById<EditText>(R.id.amountinput).toString()
//        val amount = "100.00" // Manual amount entered
        val upiUri = "upi://pay?pa=krishnapensalwar3@oksbi&pn=Krishna Pensalwar&am=$amount&cu=INR"

        val qrCodeBitmap = generateQRCode(upiUri)
        imageViewQR.setImageBitmap(qrCodeBitmap)
    }

    private fun generateQRCode(text: String): Bitmap? {
        val qrCodeWriter = QRCodeWriter()
        try {
            val bitMatrix = qrCodeWriter.encode(text, BarcodeFormat.QR_CODE, 512, 512)
            val width = bitMatrix.width
            val height = bitMatrix.height
            val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.RGB_565)
            for (x in 0 until width) {
                for (y in 0 until height) {
                    bmp.setPixel(x, y, if (bitMatrix.get(x, y)) android.graphics.Color.BLACK else android.graphics.Color.WHITE)
                }
            }
            return bmp
        } catch (e: WriterException) {
            e.printStackTrace()
        }
        return null
    }
}
