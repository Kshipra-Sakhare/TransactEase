package com.example.transact_ease.data.model

data class Transaction(
    val uid:String,
    val mid:String,
    val tid:String,
    val number: String,
    val type: String,
    val time: String,
    val amount: Double,
    val checkIcon: Int,
    val rrn:String
)