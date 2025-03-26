package com.example.transact_ease.data.model.ResetPassword

data class ResetPasswordRequest(
    val username: String,
    val oldPassword: String,
    val newPassword: String,
    val confirmNewPassword: String
)
