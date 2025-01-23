package com.example.transact_ease.data.model

data class FAQ(
    val question: String,
    val answer: String,
    var isExpanded: Boolean = false
)
