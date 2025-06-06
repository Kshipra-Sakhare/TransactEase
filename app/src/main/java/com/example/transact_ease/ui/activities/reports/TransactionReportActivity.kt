package com.example.transact_ease.ui.activities.reports

import android.Manifest
import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.provider.Settings
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.Reports.DateRangeFilter
import com.example.transact_ease.data.model.Reports.FilterValue
import com.example.transact_ease.data.model.Reports.Transaction
import com.example.transact_ease.data.model.Reports.TransactionFilter
import com.example.transact_ease.data.model.Reports.TransactionReportRequest
import com.example.transact_ease.data.model.Reports.TransactionReportResponse
import com.example.transact_ease.network.api.RetrofitClient
import com.example.transact_ease.ui.adapters.TransactionReportAdapter
import com.example.transact_ease.utils.AppConfig
import com.google.android.material.button.MaterialButton
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import android.content.Context
import android.graphics.Canvas
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager

class TransactionReportActivity : AppCompatActivity() {

    private lateinit var prefs: SharedPreferences
    private var fromDate: Calendar = Calendar.getInstance()
    private var toDate: Calendar = Calendar.getInstance()
    private var isFromDateSelected = false
    private var isToDateSelected = false
    private lateinit var transactionReportAdapter: TransactionReportAdapter
    private val TAG = "TRANSACTEASE"

    // Store report data for PDF generation
    private var currentTransactions: List<Transaction> = emptyList()
    private var currentTotalTransactions: Int = 0
    private var currentTotalAmount: String = "₹ 0.00"

    // UI Elements
    private lateinit var fromDateButton: MaterialButton
    private lateinit var toDateButton: MaterialButton
    private lateinit var applyFiltersButton: MaterialButton
    private lateinit var recyclerView: RecyclerView
    private lateinit var tvNoData: TextView
    private lateinit var tvMerchantNameValue: TextView
    private lateinit var tvMerchantIdValue: TextView
    private lateinit var tvTerminalIdValue: TextView
    private lateinit var tvLocationValue: TextView
    private lateinit var tvBatchNumberValue: TextView
    private lateinit var tvDateValue: TextView
    private lateinit var tvPrintDateValue: TextView
    private lateinit var tvGeneratedByValue: TextView
    private lateinit var tvTotalTransactionsValue: TextView
    private lateinit var tvTotalAmountValue: TextView
    private lateinit var backButton: ImageButton
    private lateinit var downloadButton: Button
    private lateinit var printButton: Button

    // Permission launcher for storage access
    private val storagePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            generateAndSavePDF()
        } else {
            Toast.makeText(this, "Storage permission is required to save PDF", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_transaction_report)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        prefs = getSharedPreferences("APOS_PREFS", MODE_PRIVATE)

        initViews()
        setupRecyclerView()
        setupDateButtons()
        setupApplyFiltersButton()
        setupDownloadButton()
        setupPrintButton()

        // Set current date as print date
        tvPrintDateValue.text = SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault()).format(Date())

        // Set merchant info from preferences if available
        tvMerchantNameValue.text = "Sai Petroleum"
        tvMerchantIdValue.text = AppConfig.MID
        tvTerminalIdValue.text = AppConfig.TID
        tvLocationValue.text = "Pune"
        tvDateValue.text = SimpleDateFormat("dd-MM-yyyy", Locale.getDefault()).format(Date())
        tvGeneratedByValue.text = "POS Operator"
    }

    private fun initViews() {
        fromDateButton = findViewById(R.id.fromDateButton)
        toDateButton = findViewById(R.id.toDateButton)
        applyFiltersButton = findViewById(R.id.applyFiltersButton)
        recyclerView = findViewById(R.id.recyclerView)
        tvNoData = findViewById(R.id.tvNoData)
        tvMerchantNameValue = findViewById(R.id.tvMerchantNameValue)
        tvMerchantIdValue = findViewById(R.id.tvMerchantIdValue)
        tvTerminalIdValue = findViewById(R.id.tvTerminalIdValue)
        tvLocationValue = findViewById(R.id.tvLocationValue)
        tvBatchNumberValue = findViewById(R.id.tvBatchNumberValue)
        tvDateValue = findViewById(R.id.tvDateValue)
        tvPrintDateValue = findViewById(R.id.tvPrintDateValue)
        tvGeneratedByValue = findViewById(R.id.tvGeneratedByValue)
        tvTotalTransactionsValue = findViewById(R.id.tvTotalTransactionsValue)
        tvTotalAmountValue = findViewById(R.id.tvTotalAmountValue)
        backButton = findViewById(R.id.backButton)
        downloadButton = findViewById(R.id.download)
        printButton = findViewById(R.id.printreceipt)
    }

    private fun setupRecyclerView() {
        transactionReportAdapter = TransactionReportAdapter()
        recyclerView.apply {
            layoutManager = LinearLayoutManager(this@TransactionReportActivity)
            adapter = transactionReportAdapter
        }
    }

    private fun setupDateButtons() {
        fromDateButton.setOnClickListener {
            showDateTimePicker(true)
        }

        toDateButton.setOnClickListener {
            showDateTimePicker(false)
        }
    }

    private fun setupApplyFiltersButton() {
        applyFiltersButton.setOnClickListener {
            if (!isFromDateSelected || !isToDateSelected) {
                Toast.makeText(this, "Please select both From Date and To Date", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            fetchTransactionReport()
        }
    }

    private fun setupDownloadButton() {
        downloadButton.setOnClickListener {
            if (currentTransactions.isEmpty()) {
                Toast.makeText(this, "No data to download. Please generate a report first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            checkPermissionAndDownload()
        }
    }

    private fun setupPrintButton() {
        printButton.setOnClickListener {
            if (currentTransactions.isEmpty()) {
                Toast.makeText(this, "No data to print. Please generate a report first.", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            printReport()
        }
    }

    private fun checkPermissionAndDownload() {
        when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q -> {
                // For Android 10+ (API 29+), no permission needed for app-specific directory
                generateAndSavePDF()
            }
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.WRITE_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED -> {
                generateAndSavePDF()
            }
            else -> {
                storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
            }
        }
    }

    private fun generateAndSavePDF() {
        try {
            val pdfDocument = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 size
            val page = pdfDocument.startPage(pageInfo)
            val canvas = page.canvas

            drawPDFContent(canvas, pageInfo.pageWidth, pageInfo.pageHeight)

            pdfDocument.finishPage(page)

            // Save PDF to file
            val fileName = "TransactionReport_${SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())}.pdf"
            val file = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                // For Android 10+, save to app-specific directory
                File(getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS), fileName)
            } else {
                // For older versions, save to Downloads directory
                File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), fileName)
            }

            val fileOutputStream = FileOutputStream(file)
            pdfDocument.writeTo(fileOutputStream)
            pdfDocument.close()
            fileOutputStream.close()

            Toast.makeText(this, "PDF saved successfully: ${file.absolutePath}", Toast.LENGTH_LONG).show()

            // Open PDF after saving
            openPDF(file)

        } catch (e: Exception) {
            Log.e(TAG, "Error generating PDF: ${e.message}")
            Toast.makeText(this, "Failed to generate PDF: ${e.message}", Toast.LENGTH_LONG).show()
        }
    }

    private fun drawPDFContent(canvas: Canvas, pageWidth: Int, pageHeight: Int) {
        val paint = Paint()
        val titlePaint = Paint().apply {
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            color = Color.BLACK
            textAlign = Paint.Align.CENTER
        }
        val headerPaint = Paint().apply {
            textSize = 14f
            typeface = Typeface.DEFAULT_BOLD
            color = Color.BLACK
        }
        val normalPaint = Paint().apply {
            textSize = 12f
            color = Color.BLACK
        }
        val tablePaint = Paint().apply {
            textSize = 10f
            color = Color.BLACK
        }

        var yPosition = 50f
        val margin = 30f

        // Title
        canvas.drawText("TRANSACTION REPORT", pageWidth / 2f, yPosition, titlePaint)
        yPosition += 40f

        // Merchant Information
        canvas.drawText("Merchant Information", margin, yPosition, headerPaint)
        yPosition += 25f

        canvas.drawText("Merchant Name: ${tvMerchantNameValue.text}", margin, yPosition, normalPaint)
        yPosition += 20f
        canvas.drawText("Merchant ID: ${tvMerchantIdValue.text}", margin, yPosition, normalPaint)
        yPosition += 20f
        canvas.drawText("Terminal ID: ${tvTerminalIdValue.text}", margin, yPosition, normalPaint)
        yPosition += 20f
        canvas.drawText("Location: ${tvLocationValue.text}", margin, yPosition, normalPaint)
        yPosition += 20f
        canvas.drawText("Report Date: ${tvDateValue.text}", margin, yPosition, normalPaint)
        yPosition += 20f
        canvas.drawText("Generated By: ${tvGeneratedByValue.text}", margin, yPosition, normalPaint)
        yPosition += 30f

        // Summary Information
        canvas.drawText("Summary", margin, yPosition, headerPaint)
        yPosition += 25f
        canvas.drawText("Total Transactions: $currentTotalTransactions", margin, yPosition, normalPaint)
        yPosition += 20f
        canvas.drawText("Total Amount: $currentTotalAmount", margin, yPosition, normalPaint)
        yPosition += 30f

        // Transaction Details Header
        if (currentTransactions.isNotEmpty()) {
            canvas.drawText("Transaction Details", margin, yPosition, headerPaint)
            yPosition += 25f

            // Draw table headers
            val colWidth = (pageWidth - 2 * margin) / 5f
            canvas.drawText("Date", margin, yPosition, tablePaint)
            canvas.drawText("ID", margin + colWidth, yPosition, tablePaint)
            canvas.drawText("Type", margin + colWidth * 2, yPosition, tablePaint)
            canvas.drawText("Amount", margin + colWidth * 3, yPosition, tablePaint)
            canvas.drawText("Status", margin + colWidth * 4, yPosition, tablePaint)
            yPosition += 15f

            // Draw line under headers
            canvas.drawLine(margin, yPosition, pageWidth - margin, yPosition, normalPaint)
            yPosition += 10f

            // Draw transaction data
            for (transaction in currentTransactions) {
                if (yPosition > pageHeight - 100) break // Prevent overflow

                val dateFormat = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                val transactionDate = try {
                    // Assuming transaction.transactionDate is in ISO format
                    val isoFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
                    val date = isoFormat.parse(transaction.transactionDate)
                    dateFormat.format(date ?: Date())
                } catch (e: Exception) {
                    transaction.transactionDate.substring(0, 10) // Fallback to first 10 chars
                }

                canvas.drawText(dateFormat.format(Date()), margin, yPosition, tablePaint)
                canvas.drawText(transaction.transactionId.takeLast(8), margin + colWidth, yPosition, tablePaint)
                canvas.drawText(transaction.transactionMode, margin + colWidth * 2, yPosition, tablePaint)
                canvas.drawText(transaction.transactionAmount.toString(), margin + colWidth * 3, yPosition, tablePaint)
                canvas.drawText(transaction.transactionStatus, margin + colWidth * 4, yPosition, tablePaint)
                yPosition += 15f

                // Draw separator line every 5 transactions
                if ((currentTransactions.indexOf(transaction) + 1) % 5 == 0) {
                    canvas.drawLine(margin, yPosition, pageWidth - margin, yPosition, Paint().apply {
                        color = Color.GRAY
                        strokeWidth = 0.5f
                    })
                    yPosition += 5f
                }
            }
        }

        // Footer
        yPosition = pageHeight - 50f
        canvas.drawText("Generated on: ${SimpleDateFormat("dd/MM/yyyy HH:mm:ss", Locale.getDefault()).format(Date())}",
            margin, yPosition, normalPaint)
    }

    private fun openPDF(file: File) {
        try {
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                flags = Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            startActivity(intent)
        } catch (e: Exception) {
            Log.e(TAG, "Error opening PDF: ${e.message}")
            Toast.makeText(this, "PDF saved but couldn't open. Check Downloads folder.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun printReport() {
        val printManager = getSystemService(Context.PRINT_SERVICE) as PrintManager
        val jobName = "TransactEase_Report"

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

                val pdi = PrintDocumentInfo.Builder("TransactionReport.pdf")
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
                    val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
                    val page = pdfDocument.startPage(pageInfo)

                    drawPDFContent(page.canvas, pageInfo.pageWidth, pageInfo.pageHeight)

                    pdfDocument.finishPage(page)
                    pdfDocument.writeTo(FileOutputStream(destination.fileDescriptor))
                    pdfDocument.close()

                    callback.onWriteFinished(arrayOf(PageRange.ALL_PAGES))

                } catch (e: Exception) {
                    Log.e(TAG, "Print error: ${e.message}")
                    callback.onWriteFailed(e.message)
                }
            }
        }

        printManager.print(jobName, printAdapter, PrintAttributes.Builder().build())
        Toast.makeText(this, "Preparing document for printing...", Toast.LENGTH_SHORT).show()
    }

    private fun showDateTimePicker(isFromDate: Boolean) {
        val calendar = if (isFromDate) fromDate else toDate

        DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                calendar.set(Calendar.YEAR, year)
                calendar.set(Calendar.MONTH, month)
                calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)

                TimePickerDialog(
                    this,
                    { _, hourOfDay, minute ->
                        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                        calendar.set(Calendar.MINUTE, minute)
                        calendar.set(Calendar.SECOND, 0)

                        if (isFromDate) {
                            isFromDateSelected = true
                            updateDateButtonText(fromDateButton, calendar.time)
                            fromDate = calendar
                        } else {
                            isToDateSelected = true
                            updateDateButtonText(toDateButton, calendar.time)
                            toDate = calendar
                        }
                    },
                    calendar.get(Calendar.HOUR_OF_DAY),
                    calendar.get(Calendar.MINUTE),
                    true
                ).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun updateDateButtonText(button: MaterialButton, date: Date) {
        val displayFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        button.text = displayFormat.format(date)
    }

    private fun getFormattedTimestamp(calendar: Calendar): String {
        val format = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault())
        format.timeZone = TimeZone.getTimeZone("UTC")
        return format.format(calendar.time)
    }

    private fun fetchTransactionReport() {
        applyFiltersButton.isEnabled = false

        val fromDateStr = getFormattedTimestamp(fromDate)
        val toDateStr = getFormattedTimestamp(toDate)

        val request = TransactionReportRequest(
            transaction = TransactionFilter(
                transactionId = FilterValue(filterApplied = false, value = ""),
                terminalId = FilterValue(filterApplied = true, value = AppConfig.TID),
                merchantId = FilterValue(filterApplied = true, value = AppConfig.MID),
                transactionDate = DateRangeFilter(
                    filterApplied = true,
                    fromValue = fromDateStr,
                    toValue = toDateStr
                )
            )
        )

        val token = "Bearer ${prefs.getString("AUTH_TOKEN", "")}"

        RetrofitClient.instance.getTransactionReport(token, request)
            .enqueue(object : Callback<TransactionReportResponse> {
                override fun onResponse(
                    call: Call<TransactionReportResponse>,
                    response: Response<TransactionReportResponse>
                ) {
                    applyFiltersButton.isEnabled = true

                    if (response.isSuccessful) {
                        val data = response.body()?.responseData
                        if (data != null) {
                            updateReportData(data.summery.totalTransactions,
                                data.summery.totalAmount,
                                data.transactions)
                        } else {
                            Log.d(TAG,"No data received from server")
                            Toast.makeText(this@TransactionReportActivity, "No data received from server", Toast.LENGTH_SHORT).show()
                        }
                    } else {
                        Log.d(TAG,"Error: ${response.code()} - ${response.message()}")
                        Toast.makeText(this@TransactionReportActivity, "Error: ${response.code()} - ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<TransactionReportResponse>, t: Throwable) {
                    applyFiltersButton.isEnabled = true
                    Log.d(TAG,"Network error: ${t.message}")
                    Toast.makeText(this@TransactionReportActivity, "Network error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    private fun updateReportData(totalTransactions: Int, totalAmount: String, transactions: List<Transaction>) {
        // Store data for PDF generation
        currentTotalTransactions = totalTransactions
        currentTotalAmount = totalAmount
        currentTransactions = transactions

        // Update summary information
        tvTotalTransactionsValue.text = totalTransactions.toString()
        tvTotalAmountValue.text = totalAmount

        // Update transaction list
        if (transactions.isEmpty()) {
            tvNoData.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            tvNoData.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
            transactionReportAdapter.submitList(transactions)

            // Set additional merchant info from the first transaction if available
            if (transactions.isNotEmpty()) {
                val firstTransaction = transactions[0]
                tvMerchantNameValue.text = firstTransaction.merchantName
                tvMerchantIdValue.text = firstTransaction.mid
                tvTerminalIdValue.text = firstTransaction.terminalid
                tvLocationValue.text = firstTransaction.location
            }
        }
    }

    fun onBackButtonClicked(view: View) {
        startActivity(
            Intent(
                this@TransactionReportActivity,
                ReportActivity::class.java
            )
        )
        finish()
    }
}