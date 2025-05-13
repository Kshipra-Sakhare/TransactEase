package com.example.transact_ease.ui.activities

import android.app.Dialog
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.*
import android.util.DisplayMetrics
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.Window
import android.view.WindowManager
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.transact_ease.R
import com.example.transact_ease.data.model.viewReceipt.FontAlignment.alignCenterSize1
import com.example.transact_ease.data.model.viewReceipt.FontAlignment.alignCenterSize2
import com.example.transact_ease.data.model.viewReceipt.FontAlignment.alignCenterSize3
import com.example.transact_ease.data.model.viewReceipt.FontAlignment.leftRightAlignment
import com.example.transact_ease.data.model.viewReceipt.Headers
import com.example.transact_ease.data.model.viewReceipt.TransactionDetails
import com.example.transact_ease.data.model.viewReceipt.requestDetails
import com.example.transact_ease.data.model.viewReceipt.viewReceiptRequest
import com.example.transact_ease.data.model.viewReceipt.viewReceiptResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.utils.LanguageUtils
import com.pos.device.printer.PrintCanvas
import com.pos.device.printer.PrintTask
import com.pos.device.printer.Printer
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.FileOutputStream
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.concurrent.CountDownLatch

class viewReceipt : AppCompatActivity() {
    val TAG = "TransactEase"
    private var paymentMode: String? = ""

    // Printer-related variables
    private var printer: Printer? = null
    private var printTask: PrintTask? = null
    private var transactionDetails: TransactionDetails? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_receipt)

        applyTranslations()

        val transactionId = intent.getStringExtra("transactionId") ?: "N/A"
        val transactionDateTime = intent.getStringExtra("transactionDateTime") ?: "N/A"

        Log.e(TAG, "Viewing Receipt for TID: $transactionId")
        Log.e(TAG, "Viewing Receipt for DateTime: $transactionDateTime")

        paymentMode = intent.getStringExtra("PAYMENT_MODE")

        when (paymentMode) {
            "IzzyPay SmartCard", "PaymentGateway" -> {
                val cardNumberLayout = findViewById<TableRow>(R.id.cardNumberLayout)
                cardNumberLayout.visibility = View.VISIBLE

                val AIDLayout = findViewById<TableRow>(R.id.AIDLayout)
                AIDLayout.visibility = View.VISIBLE

                val cardTypeLayout = findViewById<TableRow>(R.id.cardTypeLayout)
                cardTypeLayout.visibility = View.VISIBLE
            }
            "UPI" -> {
                val orderIDLayout= findViewById<TableRow>(R.id.orderIDLayout)
                orderIDLayout.visibility = View.GONE

                val UPIIDLayout = findViewById<TableRow>(R.id.UPIIDLayout)
                UPIIDLayout.visibility = View.VISIBLE
            }
        }


        // Initialize printer
        try {
            printer = Printer.getInstance()
            if (printer != null) {
                printTask = PrintTask()
                printTask!!.gray = 120
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error initializing printer: ${e.message}")
        }

        getTransactionDetails(transactionId, transactionDateTime)

        findViewById<Button>(R.id.printreceipt).setOnClickListener {
            printReceipt()
        }
    }

    private fun applyTranslations() {
        findViewById<TextView>(R.id.appTitle).text = LanguageUtils.getString(this, "payment_success.banner")
        findViewById<TextView>(R.id.tvPaymentSuccessful).text = LanguageUtils.getString(this, "payment_success.payment_successful")
        findViewById<Button>(R.id.home_vs).text = LanguageUtils.getString(this, "payment_success.back_to_dashboard")
        findViewById<Button>(R.id.printreceipt).text = LanguageUtils.getString(this, "payment_success.print_receipt")
    }

    fun onHomeButtonClicked(view: View) {
        startActivity(Intent(this, DashboardActivity::class.java))
        finish()
    }

    private fun getTransactionDetails(transactionId: String, transactionDateTime : String) {
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val token = sharedPref.getString("JWT_TOKEN", null)

        if (token.isNullOrEmpty()) {
            Toast.makeText(this, LanguageUtils.getString(this, "payment_success.user_not_authenticated"), Toast.LENGTH_SHORT).show()
            return
        }

        val request = viewReceiptRequest(
            headers = Headers("1", "CORP001", "1"),
            requestDetails = requestDetails("TransactionID", transactionId, "", "", "", "", transactionDateTime, transactionDateTime)
        )

        RetrofitClient.instance.getTransactionDetails("Bearer $token", request)
            .enqueue(object : Callback<viewReceiptResponse> {
                override fun onResponse(call: Call<viewReceiptResponse>, response: Response<viewReceiptResponse>) {
                    if (response.isSuccessful) {
                        response.body()?.let { receipt ->
                            if (receipt.responseCode == "0") {
                                populateReceipt(receipt)
                            }
                        }
                    } else {
                        Log.e(TAG, "Response Failed: ${response.errorBody()?.string()}")
                    }
                }

                override fun onFailure(call: Call<viewReceiptResponse>, t: Throwable) {
                    Log.e(TAG, "Request Failed: ${t.message}")
                }
            })
    }

    private fun populateReceipt(receipt: viewReceiptResponse) {
        val txn = receipt.responseData.firstOrNull { it.debitCredit == "Credit" } ?: return
        paymentMode = receipt.responseData.firstOrNull()?.transactionMode

        Log.d(TAG, txn.toString())

        if (paymentMode != "Cash" && paymentMode != "UPI") {
            findViewById<TableRow>(R.id.cardNumberLayout).visibility = View.VISIBLE
            findViewById<TableRow>(R.id.AIDLayout).visibility = View.VISIBLE
            findViewById<TableRow>(R.id.cardTypeLayout).visibility = View.VISIBLE
        }

        if (paymentMode == "UPI") {
            findViewById<TableRow>(R.id.orderIDLayout).visibility = View.GONE
            findViewById<TableRow>(R.id.UPIIDLayout).visibility = View.VISIBLE
        }

        // Parse the original date string
        val originalFormat = DateTimeFormatter.ISO_DATE_TIME
        val targetFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")

        runOnUiThread {
            findViewById<TextView>(R.id.amount).text = "₹${txn.transactionAmount}"
            findViewById<TextView>(R.id.merchantName).text = "Sai Petroleum"
            findViewById<TextView>(R.id.address).text = "JM ROAD PUNE"
            findViewById<TextView>(R.id.bankName).text = txn.bankName
            findViewById<TextView>(R.id.paymentMode).text = txn.transactionMode
            findViewById<TextView>(R.id.authCode).text = txn.apprCode
            // Convert and format the date
            val dateTime = LocalDateTime.parse(txn.transactionDate, originalFormat)
            findViewById<TextView>(R.id.dateTime).text = dateTime.format(targetFormat)
            findViewById<TextView>(R.id.rrn).text = txn.rrn
            findViewById<TextView>(R.id.trxnIdText).text = txn.transactionId
            findViewById<TextView>(R.id.orderIdText).text = txn.orderId
            findViewById<TextView>(R.id.cardNumber).text = txn.instrumentNumber
            findViewById<TextView>(R.id.AID).text = txn.appid
            findViewById<TextView>(R.id.acquiringBank).text = txn.bankName
            findViewById<TextView>(R.id.cardType).text = txn.instrumentType
            findViewById<TextView>(R.id.appLabel).text = "IzzyPay"
            findViewById<TextView>(R.id.transactionType).text = txn.transactionMode
            findViewById<TextView>(R.id.serialNumber).text = txn.serialNumber
            findViewById<TextView>(R.id.MidText).text = txn.mid
            findViewById<TextView>(R.id.TidText).text = txn.tid
        }
    }

    private fun printReceipt() {
        // Get all the text views with their values
        transactionDetails = collectTransactionDetails()

        // Check if device has printer support
        if (printer != null) {
            onPrintClick()
        } else {
            // Fallback to PDF printing
            Toast.makeText(this, "Printer not supported on this device. Opening PDF view.", Toast.LENGTH_SHORT).show()
            openPdfView()
        }
    }

    private fun collectTransactionDetails(): TransactionDetails {
        return TransactionDetails(
            amount = findViewById<TextView>(R.id.amount).text.toString(),
            merchantName = findViewById<TextView>(R.id.merchantName).text.toString(),
            address = findViewById<TextView>(R.id.address).text.toString(),
            bankName = findViewById<TextView>(R.id.bankName).text.toString(),
            paymentMode = findViewById<TextView>(R.id.paymentMode).text.toString(),
            authCode = findViewById<TextView>(R.id.authCode).text.toString(),
            dateTime = findViewById<TextView>(R.id.dateTime).text.toString(),
            rrn = findViewById<TextView>(R.id.rrn).text.toString(),
            transactionId = findViewById<TextView>(R.id.trxnIdText).text.toString(),
            orderId = findViewById<TextView>(R.id.orderIdText).text.toString(),
            cardNumber = findViewById<TextView>(R.id.cardNumber).text.toString(),
            aid = findViewById<TextView>(R.id.AID).text.toString(),
            apprCode = findViewById<TextView>(R.id.apprCode).text.toString(),
            acquiringBank = findViewById<TextView>(R.id.acquiringBank).text.toString(),
            cardType = findViewById<TextView>(R.id.cardType).text.toString(),
            appLabel = findViewById<TextView>(R.id.appLabel).text.toString(),
            transactionType = findViewById<TextView>(R.id.transactionType).text.toString(),
            serialNumber = findViewById<TextView>(R.id.serialNumber).text.toString(),
            mid = findViewById<TextView>(R.id.MidText).text.toString(),
            tid = findViewById<TextView>(R.id.TidText).text.toString()
        )
    }

    override fun onResume() {
        super.onResume()
        applyTranslations()
    }

    // ----------- Printer Activity Methods -----------

    private fun onPrintClick() {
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

        // Merchant Details
        setFontStyle(paint, 1, false)
        canvas.drawText(alignCenterSize1(transactionDetails!!.merchantName), paint)
        canvas.drawText(alignCenterSize1(transactionDetails!!.address), paint)
        canvas.drawText(alignCenterSize1("From " + transactionDetails!!.bankName), paint)
        setFontStyle(paint, 2, true)
        canvas.drawText(alignCenterSize2(transactionDetails!!.paymentMode), paint)
        setFontStyle(paint, 1, false)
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
        if (paymentMode != "Cash" && paymentMode != "UPI") {
            canvas.drawText(leftRightAlignment("Card Number", transactionDetails!!.cardNumber), paint)
            canvas.drawText(leftRightAlignment("AID", transactionDetails!!.aid), paint)
            canvas.drawText(leftRightAlignment("Card Type", transactionDetails!!.cardType), paint)
        }

        if(paymentMode=="UPI"){
            canvas.drawText(leftRightAlignment("UPI ID", ""), paint)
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
                transactionDetails!!.paymentMode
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
        val ret = printer!!.status

        if (ret == Printer.PRINTER_OK) {
            val result = draw2PxPoint(pCanvas.bitmap)

            printTask!!.setPrintBuffer(result)
            printer!!.startPrint(printTask) { i, printTask ->
                Log.v("ResultControl", "onResult 3 : $i")
                if (i == Printer.PRINTER_OK) {
                    Toast.makeText(applicationContext, "Printed successfully", Toast.LENGTH_LONG)
                        .show()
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
                val dialog = Dialog(this@viewReceipt)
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

    private fun openPdfView() {
        try {
            // If details are missing, just return
            if (transactionDetails == null) {
                Toast.makeText(this, "No transaction details available", Toast.LENGTH_SHORT).show()
                return
            }

            // Create a view from the receipt layout
            val inflater = LayoutInflater.from(this)
            val fullView = inflater.inflate(R.layout.activity_view_receipt, null)
            if (paymentMode != "Cash") {
                fullView.findViewById<TableRow>(R.id.cardNumberLayout).visibility = View.VISIBLE
                fullView.findViewById<TableRow>(R.id.AIDLayout).visibility = View.VISIBLE
                fullView.findViewById<TableRow>(R.id.cardTypeLayout).visibility = View.VISIBLE
            }
            val view = fullView.findViewById<LinearLayout>(R.id.receiptLayout)

            // Populate the view with transaction details
            populateReceiptViewForPdf(view)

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
            Log.e(TAG, "Error creating PDF: ${e.message}")
            Toast.makeText(this, "Failed to generate PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun populateReceiptViewForPdf(view: View) {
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
                    Log.e(TAG, "PDF creation error: ${e.message}")
                    callback.onWriteFailed(e.message)
                }
            }
        }

        printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        Toast.makeText(this, "Creating receipt PDF...", Toast.LENGTH_SHORT).show()
    }

    // Font and printer helper methods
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

    private fun draw2PxPoint(bitmap: Bitmap): ByteArray {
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