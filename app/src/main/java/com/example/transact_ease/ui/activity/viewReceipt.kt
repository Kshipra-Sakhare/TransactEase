package com.example.transact_ease.ui.activity

import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import com.example.transact_ease.R
import com.example.transact_ease.data.viewReceipt.Headers
import com.example.transact_ease.data.viewReceipt.requestDetails
import com.example.transact_ease.data.viewReceipt.viewReceiptRequest
import com.example.transact_ease.data.viewReceipt.viewReceiptResponse
import com.example.transact_ease.network.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class viewReceipt : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_receipt)

        getTransactionDetails("7585997137472724994")

        findViewById<Button>(R.id.printreceipt).setOnClickListener {
            printReceipt(findViewById(R.id.receiptLayout))
        }
    }

    fun onHomeButtonClicked(view: View) {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun getTransactionDetails(transactionId: String) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null) ?: run {
            Toast.makeText(this, "User Not Authenticated", Toast.LENGTH_SHORT).show()
            return
        }

        val request = viewReceiptRequest(
            headers = Headers("1", "CORP001", "1"),
            requestDetails = requestDetails("TransactionID", transactionId, "", "", "", "", "2025-01-29T06:09:58.858Z", "2025-01-31T06:09:58.858Z")
        )

        RetrofitClient.instance.getTransactionDetails("Bearer $token", request).enqueue(object : Callback<viewReceiptResponse> {
            override fun onResponse(call: Call<viewReceiptResponse>, response: Response<viewReceiptResponse>) {
                if (response.isSuccessful) {
                    response.body()?.let {
                        if (it.responseCode == "0") {
                            it.responseData.firstOrNull { txn -> txn.debitCredit == "Credit" }?.let { txn ->
                                runOnUiThread {
                                    findViewById<TextView>(R.id.amount).text = "₹${txn.transactionAmount}"
                                    findViewById<TextView>(R.id.merchantName).text = "Sai Petroleum"
                                    findViewById<TextView>(R.id.address).text = "JM ROAD PUNE"
                                    findViewById<TextView>(R.id.bankName).text = txn.bankName
                                    findViewById<TextView>(R.id.paymentMode).text = txn.transactionMode
                                    findViewById<TextView>(R.id.authCode).text = txn.apprCode
                                    findViewById<TextView>(R.id.dateTime).text = txn.transactionDate
                                    findViewById<TextView>(R.id.rrn).text = txn.rrn
                                    findViewById<TextView>(R.id.trxnIdText).text = txn.transactionId
                                    findViewById<TextView>(R.id.orderIdText).text = txn.orderId
                                    findViewById<TextView>(R.id.cardNumber).text = txn.instrumentNumber
                                    findViewById<TextView>(R.id.bankMID).text = txn.bankMID
                                    findViewById<TextView>(R.id.bankTID).text = txn.bankTID
                                    findViewById<TextView>(R.id.AID).text = txn.appid
                                    findViewById<TextView>(R.id.acquiringBank).text = txn.bankName
                                    findViewById<TextView>(R.id.cardType).text = txn.instrumentType
                                    findViewById<TextView>(R.id.appLabel).text = "IzzyPay"
                                    findViewById<TextView>(R.id.transactionType).text = txn.transactionType
                                    findViewById<TextView>(R.id.serialNumber).text = txn.serialNumber
                                    findViewById<TextView>(R.id.MidText).text = txn.mid
                                    findViewById<TextView>(R.id.TidText).text = txn.tid
                                }
                            }
                        }
                    }
                } else {
                    Log.e("API_ERROR", "Response failed: ${response.errorBody()?.string()}")
                }
            }

            override fun onFailure(call: Call<viewReceiptResponse>, t: Throwable) {
                Log.e("API_ERROR", "Request failed: ${t.message}")
            }
        })
    }

    private fun printReceipt(view: View) {
        val bitmap = getBitmapFromView(view) ?: return
        val printManager = getSystemService(PRINT_SERVICE) as PrintManager

        val printAdapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes?,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback?,
                extras: Bundle?
            ) {
                callback?.onLayoutFinished(
                    PrintDocumentInfo.Builder("CustomerReceipt.pdf")
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .build(), true
                )
            }

            override fun onWrite(
                pages: Array<PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                try {
                    val pdfDocument = PdfDocument()
                    val pageInfo = PdfDocument.PageInfo.Builder(bitmap.width, bitmap.height, 1).create()
                    val page = pdfDocument.startPage(pageInfo)
                    val canvas = page.canvas
                    canvas.drawBitmap(bitmap, 0f, 0f, null)
                    pdfDocument.finishPage(page)

                    destination?.let { pdfDocument.writeTo(ParcelFileDescriptor.AutoCloseOutputStream(it)) }
                    pdfDocument.close()
                    callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                } catch (e: Exception) {
                    e.printStackTrace()
                    Toast.makeText(this@viewReceipt, "Error printing receipt: ${e.message}", Toast.LENGTH_SHORT).show()
                }
            }
        }
        printManager.print("Customer Receipt", printAdapter, null)
    }

    private fun getBitmapFromView(view: View): Bitmap? {
        return Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).apply {
            val canvas = Canvas(this)
            view.draw(canvas)
        }
    }
}