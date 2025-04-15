package com.example.transact_ease.data.model.UserLogin

import android.content.Context
import android.util.Log

data class UserResponse(
    val responseCode: String,
    val responseDesc: String,
    val responseTime: String,
    val responseData: ResponseData
)

data class ResponseData(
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
    val pincode: String
){
    companion object {
        fun saveToPreferences(context: Context, profile: ResponseData) {
            val sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            sharedPref.edit().apply {
                putInt("USER_UID", profile.uid)
                putString("USER_USERNAME", profile.username)
                putString("USER_FULLNAME", profile.fullname)
                putString("USER_PHONE", profile.phonenumber)
                putString("USER_ROLE", profile.role)
                putString("USER_EMAIL", profile.email)
                putString("USER_STATE", profile.state)
                putString("USER_CITY", profile.city)
                putString("USER_SOL_ID", profile.sol_id)
                putString("USER_EMPLOYEE_ID", profile.employeeid)
                putString("USER_LAST_LOGIN", profile.lastlogin)
                putString("USER_PINCODE", profile.pincode)
                apply()
            }
        }

        fun getFromPreferences(context: Context): ResponseData? {
            val sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            return try {
                ResponseData(
                    uid = sharedPref.getInt("USER_UID", -1),
                    username = sharedPref.getString("USER_USERNAME", null) ?: throw Exception("Username not found"),
                    fullname = sharedPref.getString("USER_FULLNAME", null) ?: throw Exception("Fullname not found"),
                    phonenumber = sharedPref.getString("USER_PHONE", null) ?: throw Exception("Phone not found"),
                    role = sharedPref.getString("USER_ROLE", null) ?: throw Exception("Role not found"),
                    email = sharedPref.getString("USER_EMAIL", null) ?: throw Exception("Email not found"),
                    state = sharedPref.getString("USER_STATE", null) ?: throw Exception("State not found"),
                    city = sharedPref.getString("USER_CITY", null) ?: throw Exception("City not found"),
                    sol_id = sharedPref.getString("USER_SOL_ID", null) ?: throw Exception("SOL ID not found"),
                    employeeid = sharedPref.getString("USER_EMPLOYEE_ID", null) ?: throw Exception("Employee ID not found"),
                    lastlogin = sharedPref.getString("USER_LAST_LOGIN", null),
                    pincode = sharedPref.getString("USER_PINCODE", null) ?: throw Exception("Pincode not found")
                )
            } catch (e: Exception) {
                Log.e("UserProfile", "Error loading profile: ${e.message}")
                null
            }
        }

        fun clearProfile(context: Context) {
            val sharedPref = context.getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
            sharedPref.edit().clear().apply()
        }
    }
}







