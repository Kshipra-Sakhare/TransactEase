package com.example.transact_ease.data.UserLogin

data class UserResponse(
    val uid: Int,
    val username: String,
    val fullname: String,
    val phonenumber: String,
    val role: String,
    val email: String,
    val state: String,
    val city: String,
    val sol_id: String,
    val employeeid: String,
    val lastlogin: String?,
    val pincode: String,
    val password: String?
)


