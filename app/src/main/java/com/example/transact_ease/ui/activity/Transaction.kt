package com.example.transact_ease.ui.activity

data class Transaction(
    val number: String,
    val type: String,
    val time: String,
    val amount: Double,
    val checkIcon: Int
)
