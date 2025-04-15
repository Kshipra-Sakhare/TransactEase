package com.example.transact_ease.data.model.viewReceipt

import android.content.Context
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.pdf.PrintedPdfDocument
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TextView
import com.example.transact_ease.R
import java.io.FileOutputStream

class ReceiptPrintDocumentAdapter(
    private val context: Context,
    private val transactionDetails: TransactionDetails
) : PrintDocumentAdapter() {

    override fun onLayout(
        oldAttributes: PrintAttributes?,
        newAttributes: PrintAttributes,
        cancellationSignal: CancellationSignal?,
        callback: LayoutResultCallback,
        extras: Bundle?
    ) {
        // If cancellation was requested, inform the callback and return
        if (cancellationSignal?.isCanceled == true) {
            callback.onLayoutCancelled()
            return
        }

        // Create PDF document info with one page
        val pdi = PrintDocumentInfo.Builder("receipt.pdf")
            .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
            .setPageCount(1)
            .build()

        // Inform callback that layout completed successfully
        callback.onLayoutFinished(pdi, true)
    }

    override fun onWrite(
        pages: Array<out PageRange>,
        destination: ParcelFileDescriptor,
        cancellationSignal: CancellationSignal?,
        callback: WriteResultCallback
    ) {
        // Initialize an inflater and the receipt layout view
        val inflater = LayoutInflater.from(context)
        val view = inflater.inflate(R.layout.activity_view_receipt, null)

        // Set the values in the view
        populateReceiptView(view)

        // Measure and layout the view according to print attributes
        val wm = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
        val displayMetrics = DisplayMetrics()
        wm.defaultDisplay.getMetrics(displayMetrics)

        // Set layout size based on display width
        view.measure(
            View.MeasureSpec.makeMeasureSpec(displayMetrics.widthPixels, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
        )

        // Layout the view
        view.layout(0, 0, view.measuredWidth, view.measuredHeight)

        // Create the PDF document
        try {
            val pdfDocument = PrintedPdfDocument(context, PrintAttributes.Builder().build())
            val page = pdfDocument.startPage(0)
            val canvas = page.canvas

            // Calculate scaling factors to fit the view on the PDF page
            val scaleFactor = Math.min(
                canvas.width.toFloat() / view.width.toFloat(),
                canvas.height.toFloat() / view.height.toFloat()
            )

            // Apply scale and draw the view
            canvas.save()
            canvas.scale(scaleFactor, scaleFactor)
            view.draw(canvas)
            canvas.restore()

            // Finish the page and write PDF to destination
            pdfDocument.finishPage(page)
            pdfDocument.writeTo(FileOutputStream(destination.fileDescriptor))
            pdfDocument.close()

            // Inform callback that write completed successfully
            callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
        } catch (e: Exception) {
            Log.e("PDFPrintDocumentAdapter", "Error writing PDF: ${e.message}")
            callback.onWriteFailed(e.message)
        }
    }

    private fun populateReceiptView(view: View) {
        // Find all views in the layout and set their values from transactionDetails
        view.findViewById<TextView>(R.id.amount).text = transactionDetails.amount
        view.findViewById<TextView>(R.id.merchantName).text = transactionDetails.merchantName
        view.findViewById<TextView>(R.id.address).text = transactionDetails.address
        view.findViewById<TextView>(R.id.bankName).text = transactionDetails.bankName
        view.findViewById<TextView>(R.id.paymentMode).text = transactionDetails.paymentMode
        view.findViewById<TextView>(R.id.authCode).text = transactionDetails.authCode
        view.findViewById<TextView>(R.id.dateTime).text = transactionDetails.dateTime
        view.findViewById<TextView>(R.id.rrn).text = transactionDetails.rrn
        view.findViewById<TextView>(R.id.trxnIdText).text = transactionDetails.transactionId
        view.findViewById<TextView>(R.id.orderIdText).text = transactionDetails.orderId
        view.findViewById<TextView>(R.id.cardNumber).text = transactionDetails.cardNumber
        view.findViewById<TextView>(R.id.AID).text = transactionDetails.aid
        view.findViewById<TextView>(R.id.apprCode).text = transactionDetails.apprCode
        view.findViewById<TextView>(R.id.acquiringBank).text = transactionDetails.acquiringBank
        view.findViewById<TextView>(R.id.cardType).text = transactionDetails.cardType
        view.findViewById<TextView>(R.id.appLabel).text = transactionDetails.appLabel
        view.findViewById<TextView>(R.id.transactionType).text = transactionDetails.transactionType
        view.findViewById<TextView>(R.id.serialNumber).text = transactionDetails.serialNumber
        view.findViewById<TextView>(R.id.MidText).text = transactionDetails.mid
        view.findViewById<TextView>(R.id.TidText).text = transactionDetails.tid

        // Hide buttons at the bottom as they're not needed in the PDF
        view.findViewById<LinearLayout>(R.id.bottom_layout)?.visibility = View.GONE
    }
}