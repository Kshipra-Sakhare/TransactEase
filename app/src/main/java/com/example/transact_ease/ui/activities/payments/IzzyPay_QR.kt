package com.example.transact_ease.ui.activities.payments

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.R
import com.example.transact_ease.data.model.UserLogin.ResponseData
import com.example.transact_ease.utils.TransactionUtils.generateRequestId
import com.google.zxing.BarcodeFormat
import com.google.zxing.WriterException
import com.google.zxing.qrcode.QRCodeWriter
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener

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
        val requestId = generateRequestId()
        val amountStr = intent.getStringExtra("transactionAmount")
        val amount = amountStr?.toDoubleOrNull() ?: 0.0
        Log.d("amount","$amount")

        // Construct UPI payment URI
        val upiUri = Uri.Builder()
            .scheme("upi")
            .authority("pay")
            .appendQueryParameter("pa", merchantId)
            .appendQueryParameter("pn", shopName)
            .appendQueryParameter("am", amount.toString())
            .appendQueryParameter("cu", "INR")
            .appendQueryParameter("uid", userId.toString())
            .appendQueryParameter("tid", terminalId)
            .appendQueryParameter("tt", transactionToken)
            .appendQueryParameter("txnid", transactionId)
            .appendQueryParameter("rid", requestId)
            .build()
            .toString()



        // Construct group name
        val groupName = "${merchantId}_${terminalId}_${requestId}_${transactionToken}_${transactionId}"

        // Generate and set QR Code
        val qrBitmap = generateQRCode(upiUri)
        qrImageView.setImageBitmap(qrBitmap)

        // Auto-redirect to success screen after 1 minute (60,000 ms)
        android.os.Handler(mainLooper).postDelayed({
            // Start PaymentSuccess activity (replace with your actual class name)
            val intent = Intent(this, PaymentSuccessActivity::class.java)  // Replace with actual class
            intent.putExtra("transactionId", transactionId)
            intent.putExtra("amount", amount)
            startActivity(intent)
            finish()
        }, 60000)

        // Create WebSocket session
        createWebSocketSession(groupName)


    }

    private fun createWebSocketSession(groupName: String) {
        val client = okhttp3.OkHttpClient()
        val request = okhttp3.Request.Builder()
            .url("ws://13.201.218.178:7170/gateway/paymentHub") // URL for WebSocket connection
            .build()

        // Define a listener to handle WebSocket events
        val listener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                // WebSocket connection is opened, now send the groupName
                val message = "groupName:$groupName"  // You can format your message as needed
                webSocket.send(message)  // Send groupName message to WebSocket server

                // Optionally, log a confirmation
                Log.d("WebSocket", "Group name $groupName sent after connection established")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                // Handle incoming messages from WebSocket server
                Log.d("WebSocket", "Received message: $text")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                // Handle errors
                Log.e("WebSocket", "Error: ${t.message}")
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                // Handle WebSocket closing
                Log.d("WebSocket", "Closing: $reason")
            }
        }

        // Create WebSocket and attach listener
        client.newWebSocket(request, listener)

        // Optional: shut down dispatcher if you're not using WebSocket again
        client.dispatcher.executorService.shutdown()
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
