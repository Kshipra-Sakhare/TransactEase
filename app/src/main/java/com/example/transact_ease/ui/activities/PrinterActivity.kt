package com.example.transact_ease.ui.activities


import android.app.Dialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.LinearLayout
import android.widget.TableRow
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.R
import com.example.transact_ease.data.model.viewReceipt.FontAlignment.alignCenterSize1
import com.example.transact_ease.data.model.viewReceipt.FontAlignment.alignCenterSize2
import com.example.transact_ease.data.model.viewReceipt.FontAlignment.alignCenterSize3
import com.example.transact_ease.data.model.viewReceipt.FontAlignment.leftRightAlignment
import com.example.transact_ease.data.model.viewReceipt.TransactionDetails
import com.pos.device.printer.PrintCanvas
import com.pos.device.printer.PrintTask
import com.pos.device.printer.Printer
import java.io.FileOutputStream
import java.util.concurrent.CountDownLatch

class PrinterActivity : AppCompatActivity() {
    private var printer: Printer? = null
    private var printTask: PrintTask? = null
    private var transactionDetails: TransactionDetails? = null
    private var paymentMode:String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_printer)

        paymentMode=intent.getStringExtra("PAYMENT_MODE")

        try {
            // Try to initialize printer
            printer = Printer.getInstance()

            // Check if printer is supported
            if (printer != null) {
                printTask = PrintTask()
                printTask!!.gray = 120

                // Get transaction details if available
                if (intent.hasExtra("TRANSACTION_DETAILS")) {
                    transactionDetails = intent.getSerializableExtra("TRANSACTION_DETAILS") as TransactionDetails?

                    // Auto-print if we have data
                    if (transactionDetails != null) {
                        onPrintClick()
                    }
                }
            } else {
                // Printer not supported, show PDF version
                Toast.makeText(this, "Printer not supported on this device. Opening PDF view.", Toast.LENGTH_SHORT).show()
                openPdfView()
            }
        } catch (e: Exception) {
            // If any exception occurs during printer initialization, fallback to PDF
            Log.e("PrinterActivity", "Error initializing printer: ${e.message}")
            Toast.makeText(this, "Cannot access printer. Opening PDF view.", Toast.LENGTH_SHORT).show()
            openPdfView()
        }
    }

    fun onPrintClick() {
        if (transactionDetails == null) {
            Toast.makeText(this, "No transaction details available", Toast.LENGTH_SHORT).show()
            return
        }

        val canvas = PrintCanvas()
        val paint = Paint()

        // Header
        setFontStyle(paint, 2, true)
        canvas.drawText(alignCenterSize2("IzzyPay"), paint)
        setFontStyle(paint, 2, false)
        canvas.drawText(alignCenterSize2("Payment Successful"), paint)
        canvas.drawText("                                        ", paint)

        // Amount
        setFontStyle(paint, 3, true)
        canvas.drawText(alignCenterSize3(transactionDetails!!.amount), paint)
        //canvas.drawText("                                        ", paint)

        // Merchant Details
        setFontStyle(paint, 1, false)
        canvas.drawText(alignCenterSize1(transactionDetails!!.merchantName), paint)
        canvas.drawText(alignCenterSize1(transactionDetails!!.address), paint)
        canvas.drawText(alignCenterSize1("From " + transactionDetails!!.bankName), paint)
        canvas.drawText(alignCenterSize1(transactionDetails!!.paymentMode), paint)
        canvas.drawText(alignCenterSize1("Auth Code: " + transactionDetails!!.authCode), paint)
        canvas.drawText(alignCenterSize1(transactionDetails!!.dateTime), paint)
        canvas.drawText(alignCenterSize1("RRN: " + transactionDetails!!.rrn), paint)

        printLine(paint, canvas)

        // Payment Details Section
        setFontStyle(paint, 2, true)
        canvas.drawText(alignCenterSize2("Payment Details"), paint)
        canvas.drawText("                                        ", paint)

        // Transaction Details
        setFontStyle(paint, 1, false)
        canvas.drawText(
            leftRightAlignment("Transaction ID", transactionDetails!!.transactionId),
            paint
        )
        canvas.drawText(leftRightAlignment("Order ID", transactionDetails!!.orderId), paint)
        if(paymentMode!="Cash"){
            canvas.drawText(leftRightAlignment("Card Number", transactionDetails!!.cardNumber), paint)
            canvas.drawText(leftRightAlignment("AID", transactionDetails!!.aid), paint)
            canvas.drawText(leftRightAlignment("Card Type", transactionDetails!!.cardType), paint)
        }

        canvas.drawText(leftRightAlignment("APPR Code", transactionDetails!!.apprCode), paint)
        canvas.drawText(
            leftRightAlignment("Acquiring Bank", transactionDetails!!.acquiringBank),
            paint
        )
        canvas.drawText(leftRightAlignment("App Label", transactionDetails!!.appLabel), paint)
        canvas.drawText(
            leftRightAlignment(
                "Transaction Type",
                transactionDetails!!.transactionType
            ), paint
        )
        canvas.drawText(
            leftRightAlignment("Serial Number", transactionDetails!!.serialNumber),
            paint
        )
        canvas.drawText(leftRightAlignment("MID", transactionDetails!!.mid), paint)
        canvas.drawText(leftRightAlignment("TID", transactionDetails!!.tid), paint)

        printLine(paint, canvas)

        // Footer
        setFontStyle(paint, 1, false)
        canvas.drawText(alignCenterSize1("I agree to pay as per the service agreement."), paint)
        canvas.drawText("                                        ", paint)
        canvas.drawText(alignCenterSize1("Customer Copy"), paint)
        canvas.drawText("                                        ", paint)
        setFontStyle(paint, 1, false)
        canvas.drawText(alignCenterSize1("APOS Version 1.0.0"), paint)

        // Send to printer
        printData(canvas)
    }

    private fun printData(pCanvas: PrintCanvas): Int {
        val latch = CountDownLatch(1)
        val ret = printer!!.status

        if (ret == Printer.PRINTER_OK) {
            val result = draw2PxPoint(pCanvas.bitmap)

            printTask!!.setPrintBuffer(result)
            printer!!.startPrint(printTask) { i, printTask ->
                Log.v("ResultControl", "onResult 3 : $i")
                if (i == Printer.PRINTER_OK) {
                    Toast.makeText(applicationContext, "Printed successfully", Toast.LENGTH_LONG)
                        .show()
                    // Return to previous screen after successful printing
                    finish()
                } else if (i == Printer.PRINTER_STATUS_PAPER_LACK) {
                    showDialoguePaper(pCanvas)
                } else {
                    Toast.makeText(applicationContext, "Printing error: $i", Toast.LENGTH_LONG)
                        .show()
                }
            }
        } else if (ret == Printer.PRINTER_STATUS_BUSY) {
            Toast.makeText(applicationContext, "Printer busy try again later", Toast.LENGTH_LONG)
                .show()
        } else if (ret == Printer.PRINTER_STATUS_PAPER_LACK) {
            showDialoguePaper(pCanvas)
        } else {
            Toast.makeText(applicationContext, "Please insert paper roll", Toast.LENGTH_LONG).show()
        }
        return ret
    }

    fun showDialoguePaper(pCanvas: PrintCanvas) {
        try {
            runOnUiThread {
                val dialog = Dialog(this@PrinterActivity)
                dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
                dialog.setContentView(R.layout.layout_customerdialog)
                val text = dialog.findViewById<TextView>(R.id.textDialog)
                text.text = "Please insert paper roll"
                dialog.window!!.setType(WindowManager.LayoutParams.TYPE_APPLICATION_PANEL)
                dialog.setCancelable(false)
                dialog.setCanceledOnTouchOutside(false)
                val declineButton = dialog.findViewById<TextView>(R.id.declineButton)
                val textview_no = dialog.findViewById<TextView>(R.id.textview_no)
                textview_no.visibility = View.GONE
                declineButton.text = "OK"
                declineButton.setOnClickListener {
                    dialog.dismiss()
                    printData(pCanvas)
                }
                dialog.show()
            }
        } catch (ne: NullPointerException) {
            ne.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    // Add this helper method to the companion object
    companion object {
        private fun setFontStyle(paint: Paint, size: Int, isBold: Boolean) {
            if (isBold) {
                val MONOSPACE_BOLD = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
                paint.setTypeface(MONOSPACE_BOLD)
            } else {
                paint.setTypeface(Typeface.MONOSPACE)
            }

            when (size) {
                0 -> paint.textSize = 12f // Smallest
                1 -> paint.textSize = 16f // Normal
                2 -> paint.textSize = 22f // Large
                3 -> paint.textSize = 30f // Extra Large
                4 -> paint.textSize = 14f // Small
                else -> paint.textSize = 16f // Default
            }
        }

        private fun printLine(paint: Paint, canvas: PrintCanvas) {
            val line = "--------------------------------------"
            setFontStyle(paint, 1, true)
            canvas.drawText(line, paint)
        }

        fun draw2PxPoint(bitmap: Bitmap): ByteArray {
            val height = bitmap.height
            val width = bitmap.width
            val square = height * width

            val pixels = IntArray(square)
            bitmap.getPixels(pixels, 0, width, 0, 0, width, height)
            val data = ByteArray(square shr 3)
            var B = 0
            var b = 0
            val bits = byteArrayOf(0x80.toByte(), 0x40, 0x20, 0x10, 0x08, 0x04, 0x02, 0x01)
            for (i in 0..<square) {
                if (pixels[i] < -7829368) { //- 0x888888
                    data[B] = (data[B].toInt() or bits[b].toInt()).toByte()
                }

                if (b == 7) {
                    b = 0
                    B++
                } else {
                    b++
                }
            }
            return data
        }
    }

    private fun openPdfView() {
        try {
            transactionDetails = intent.getSerializableExtra("TRANSACTION_DETAILS") as TransactionDetails?
            // If details are missing, just return to previous activity
            if (transactionDetails == null) {
                Toast.makeText(this, "No transaction details available", Toast.LENGTH_SHORT).show()
                finish()
                return
            }

            // Create a view from the receipt layout
            val inflater = LayoutInflater.from(this)
            val fullView = inflater.inflate(R.layout.activity_view_receipt, null)
            if(paymentMode!="Cash"){
                fullView.findViewById<TableRow>(R.id.cardNumberLayout).visibility=View.VISIBLE
                fullView.findViewById<TableRow>(R.id.AIDLayout).visibility=View.VISIBLE
                fullView.findViewById<TableRow>(R.id.cardTypeLayout).visibility=View.VISIBLE
            }
            val view = fullView.findViewById<LinearLayout>(R.id.receiptLayout)

            // Populate the view with transaction details
            populateReceiptView(view)

            // Layout the view
            val displayMetrics = DisplayMetrics()
            windowManager.defaultDisplay.getMetrics(displayMetrics)
            val width = displayMetrics.widthPixels

            view.measure(
                View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
                View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            )
            view.layout(0, 0, view.measuredWidth, view.measuredHeight)

            // Create bitmap and draw view to it
            val bitmap = getBitmapFromView(view)

            // Create print job
            createPdfFromBitmap(bitmap)

        } catch (e: Exception) {
            Log.e("PrinterActivity", "Error creating PDF: ${e.message}")
            Toast.makeText(this, "Failed to generate PDF: ${e.message}", Toast.LENGTH_LONG).show()
            finish()
        }
    }

    private fun populateReceiptView(view: View) {
        // Hide buttons at the bottom
        view.findViewById<LinearLayout>(R.id.bottom_layout)?.visibility = View.GONE

        // Populate all fields with transaction details
        view.findViewById<TextView>(R.id.amount).text = transactionDetails!!.amount
        view.findViewById<TextView>(R.id.merchantName).text = transactionDetails!!.merchantName
        view.findViewById<TextView>(R.id.address).text = transactionDetails!!.address
        view.findViewById<TextView>(R.id.bankName).text = transactionDetails!!.bankName
        view.findViewById<TextView>(R.id.paymentMode).text = transactionDetails!!.paymentMode
        view.findViewById<TextView>(R.id.authCode).text = transactionDetails!!.authCode
        view.findViewById<TextView>(R.id.dateTime).text = transactionDetails!!.dateTime
        view.findViewById<TextView>(R.id.rrn).text = transactionDetails!!.rrn
        view.findViewById<TextView>(R.id.trxnIdText).text = transactionDetails!!.transactionId
        view.findViewById<TextView>(R.id.orderIdText).text = transactionDetails!!.orderId
        view.findViewById<TextView>(R.id.cardNumber).text = transactionDetails!!.cardNumber
        view.findViewById<TextView>(R.id.AID).text = transactionDetails!!.aid
        view.findViewById<TextView>(R.id.apprCode).text = transactionDetails!!.apprCode
        view.findViewById<TextView>(R.id.acquiringBank).text = transactionDetails!!.acquiringBank
        view.findViewById<TextView>(R.id.cardType).text = transactionDetails!!.cardType
        view.findViewById<TextView>(R.id.appLabel).text = transactionDetails!!.appLabel
        view.findViewById<TextView>(R.id.transactionType).text = transactionDetails!!.transactionType
        view.findViewById<TextView>(R.id.serialNumber).text = transactionDetails!!.serialNumber
        view.findViewById<TextView>(R.id.MidText).text = transactionDetails!!.mid
        view.findViewById<TextView>(R.id.TidText).text = transactionDetails!!.tid
    }

    private fun getBitmapFromView(view: View): Bitmap {
        return Bitmap.createBitmap(view.measuredWidth, view.measuredHeight, Bitmap.Config.ARGB_8888).apply {
            val canvas = Canvas(this)
            view.draw(canvas)
        }
    }

    private fun createPdfFromBitmap(bitmap: Bitmap) {
        val printManager = getSystemService(Context.PRINT_SERVICE) as PrintManager
        val jobName = "TransactEase_Receipt_${transactionDetails!!.transactionId}"

        val printAdapter = object : PrintDocumentAdapter() {
            override fun onLayout(
                oldAttributes: PrintAttributes?,
                newAttributes: PrintAttributes,
                cancellationSignal: CancellationSignal?,
                callback: LayoutResultCallback,
                extras: Bundle?
            ) {
                if (cancellationSignal?.isCanceled == true) {
                    callback.onLayoutCancelled()
                    return
                }

                val pdi = PrintDocumentInfo.Builder("CustomerReceipt.pdf")
                    .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                    .setPageCount(1)
                    .build()

                callback.onLayoutFinished(pdi, true)
            }

            override fun onWrite(
                pages: Array<out PageRange>,
                destination: ParcelFileDescriptor,
                cancellationSignal: CancellationSignal?,
                callback: WriteResultCallback
            ) {
                try {
                    val pdfDocument = PdfDocument()

                    // Create page info - standard A4 size works well
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                    val page = pdfDocument.startPage(pageInfo)

                    // Draw bitmap to canvas with proper scaling
                    val canvas = page.canvas
                    val scaleFactor = minOf(
                        pageInfo.pageWidth.toFloat() / bitmap.width,
                        pageInfo.pageHeight.toFloat() / bitmap.height
                    )

                    val scaledWidth = (bitmap.width * scaleFactor).toInt()
                    val scaledHeight = (bitmap.height * scaleFactor).toInt()

                    // Center on page
                    val left = (pageInfo.pageWidth - scaledWidth) / 2f
                    val top = (pageInfo.pageHeight - scaledHeight) / 2f

                    val scaledBitmap = Bitmap.createScaledBitmap(
                        bitmap,
                        scaledWidth,
                        scaledHeight,
                        true
                    )

                    canvas.drawBitmap(scaledBitmap, left, top, null)

                    // Finish page and write to PDF
                    pdfDocument.finishPage(page)
                    pdfDocument.writeTo(FileOutputStream(destination.fileDescriptor))
                    pdfDocument.close()

                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))

                    // Cleanup the bitmaps to free memory
                    scaledBitmap.recycle()
                    bitmap.recycle()

                } catch (e: Exception) {
                    Log.e("PrinterActivity", "PDF creation error: ${e.message}")
                    callback.onWriteFailed(e.message)
                }
            }
        }

        printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        Toast.makeText(this, "Creating receipt PDF...", Toast.LENGTH_SHORT).show()
    }
}