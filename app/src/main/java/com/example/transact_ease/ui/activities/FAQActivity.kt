package com.example.transact_ease.ui.activities

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.transact_ease.R
import com.example.transact_ease.data.model.FAQ.FAQ
import com.example.transact_ease.ui.adapters.FAQAdapter
import com.example.transact_ease.utils.LanguageUtils
import android.widget.TextView

class FAQActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_faqactivity)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Update UI with translations
        updateUITexts()

        // Initialize FAQ list with translated content
        val faqList = getTranslatedFAQList()

        // Set up RecyclerView
        val recyclerView: RecyclerView = findViewById(R.id.recyclerViewFAQs)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = FAQAdapter(faqList)
    }

    private fun updateUITexts() {
        // Update the title TextView with translated text
        findViewById<TextView>(R.id.FAQTitle).text = LanguageUtils.getString(this, "faq.title")
    }

    private fun getTranslatedFAQList(): List<FAQ> {
        return listOf(
            FAQ(
                LanguageUtils.getString(this, "faq.question_1"),
                LanguageUtils.getString(this, "faq.answer_1")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_2"),
                LanguageUtils.getString(this, "faq.answer_2")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_3"),
                LanguageUtils.getString(this, "faq.answer_3")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_4"),
                LanguageUtils.getString(this, "faq.answer_4")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_5"),
                LanguageUtils.getString(this, "faq.answer_5")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_6"),
                LanguageUtils.getString(this, "faq.answer_6")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_7"),
                LanguageUtils.getString(this, "faq.answer_7")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_8"),
                LanguageUtils.getString(this, "faq.answer_8")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_9"),
                LanguageUtils.getString(this, "faq.answer_9")
            ),
            FAQ(
                LanguageUtils.getString(this, "faq.question_10"),
                LanguageUtils.getString(this, "faq.answer_10")
            )
        )
    }

    override fun onResume() {
        super.onResume()
        // Refresh UI with translations when activity resumes
        updateUITexts()
        val recyclerView: RecyclerView = findViewById(R.id.recyclerViewFAQs)
        recyclerView.adapter = FAQAdapter(getTranslatedFAQList())
    }
}