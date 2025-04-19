package com.example.transact_ease.data.model.Dashboard

data class DashboardRequest(
    val userId: String,
    val userRole: String,
    val fromDate: String,
    val toDate: String,
    val period: String,
    val mid: String,
    val tid: String
)
