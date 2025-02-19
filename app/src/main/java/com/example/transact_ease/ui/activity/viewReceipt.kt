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
import android.view.LayoutInflater
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.transact_ease.R
import com.example.transact_ease.databinding.ActivityConfirmNewPasswordBinding
import com.example.transact_ease.databinding.ActivityViewReceiptBinding

class viewReceipt : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_view_receipt)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val amount = findViewById<TextView>(R.id.amount)
        val trxnIdText = findViewById<TextView>(R.id.trxnIdText)
        val TidText = findViewById<TextView>(R.id.TidText)
        val MidText = findViewById<TextView>(R.id.MidText)
        val dateTime = findViewById<TextView>(R.id.dateTimeText)

        val transactionAmount = intent.getDoubleExtra("transactionAmount", 0.0)
        val uid = intent.getStringExtra("uid")
        val mid = intent.getStringExtra("mid")
        val tid = intent.getStringExtra("tid")
        val transactionMode = intent.getStringExtra("transactionMode")
        val transactionType = intent.getStringExtra("transactionType")
        val transactionTime = intent.getStringExtra("transactionTime")
        val transactionNumber = intent.getStringExtra("transactionNumber")
        val tmtext = intent.getStringExtra("transactionAmount")
//        amount.text = String.format("₹%.2f", tmtext)
        amount.text = tmtext
        trxnIdText.text = transactionNumber
        TidText.text = tid.toString()
        MidText.text = mid.toString()
        dateTime.text = transactionTime.toString()
    }

    fun onHomeButtonClicked(view: View) {
        startActivity(Intent(this@viewReceipt, DashboardActivity::class.java))
        finish()
    }

    fun onPrintCustomerReceiptClicked(view: View) {
        try {
            // Get the transaction amount from intent
            val transactionAmount = intent.getDoubleExtra("transactionAmount", 0.0)

            // Inflate the view_receipt.xml layout
            val inflater = LayoutInflater.from(this)
            val receiptView = inflater.inflate(R.layout.activity_view_receipt, null)

            // Set the amount in the new view
            val amountTextView = receiptView.findViewById<TextView>(R.id.amount)
            amountTextView.text = String.format("₹%.2f", transactionAmount)

            // Find the LinearLayout containing the buttons
            val buttonsLayout = receiptView.findViewById<LinearLayout>(R.id.bottom_layout)
            val topBar = receiptView.findViewById<CardView>(R.id.topBar)

            // Hide the LinearLayout before rendering the receipt
            buttonsLayout.visibility = View.GONE
            topBar.visibility = View.GONE

            // Measure and layout the receipt view
            receiptView.measure(
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            receiptView.layout(0, 0, receiptView.measuredWidth, receiptView.measuredHeight)

            // Render the receipt view to a Bitmap
            val receiptBitmap = Bitmap.createBitmap(
                receiptView.measuredWidth,
                receiptView.measuredHeight,
                Bitmap.Config.ARGB_8888
            )
            val canvas = Canvas(receiptBitmap)
            receiptView.draw(canvas)

            // Make the LinearLayout visible again if needed
            buttonsLayout.visibility = View.VISIBLE
            topBar.visibility = View.VISIBLE

            // Use the Bitmap for printing
            printReceipt(receiptBitmap)
        } catch (e: Exception) {
            e.printStackTrace()
            Toast.makeText(this, "Error preparing receipt: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    private fun printReceipt(bitmap: Bitmap) {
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
                        .build(),
                    true
                )
            }

            override fun onWrite(
                pages: Array<PageRange>?,
                destination: ParcelFileDescriptor?,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback?
            ) {
                destination?.let { parcelFileDescriptor ->
                    try {
                        val pdfDocument = PdfDocument()

                        // Create PDF page with appropriate scaling
                        val pageInfo = PdfDocument.PageInfo.Builder(
                            bitmap.width,
                            bitmap.height,
                            1
                        ).create()

                        val page = pdfDocument.startPage(pageInfo)
                        val canvas = page.canvas

                        // Draw bitmap with scaling if needed
                        val scaleX = pageInfo.pageWidth.toFloat() / bitmap.width
                        val scaleY = pageInfo.pageHeight.toFloat() / bitmap.height
                        canvas.scale(scaleX, scaleY)
                        canvas.drawBitmap(bitmap, 0f, 0f, null)

                        pdfDocument.finishPage(page)

                        val outputStream = ParcelFileDescriptor.AutoCloseOutputStream(parcelFileDescriptor)
                        pdfDocument.writeTo(outputStream)

                        pdfDocument.close()
                        outputStream.close()

                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        e.printStackTrace()
                        callback?.onWriteFinished(null)
                        Toast.makeText(this@viewReceipt, "Error printing receipt: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }

        printManager.print("Customer Receipt", printAdapter, null)
    }
}