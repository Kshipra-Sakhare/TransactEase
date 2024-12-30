package com.example.transact_ease.ui.activity

import android.util.Log
import javax.mail.Message
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage
import java.util.Properties

class EmailService {
    private val TAG = "EmailService"
    private val senderEmail = "kshiprasakhare2202@gmail.com"
    private val senderPassword = "sldp pxto cgyh kdof"

    suspend fun sendOTP(recipientEmail: String, otp: String): Result<Boolean> {
        return try {
            val props = Properties().apply {
                put("mail.smtp.auth", "true")
                put("mail.smtp.starttls.enable", "true")
                put("mail.smtp.host", "smtp.gmail.com")
                put("mail.smtp.port", "587")
                put("mail.smtp.ssl.trust", "smtp.gmail.com")
                // Add debug property
                put("mail.debug", "true")
            }

            val session = Session.getInstance(props, object : javax.mail.Authenticator() {
                override fun getPasswordAuthentication() =
                    javax.mail.PasswordAuthentication(senderEmail, senderPassword)
            })

            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(senderEmail))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail))
                subject = "Password Reset OTP"
                setText("""
                    Your OTP for password reset is: $otp
                    
                    This OTP will expire in 10 minutes.
                    If you didn't request this password reset, please ignore this email.
                    
                    Best regards,
                    APOS SmartCard Team
                """.trimIndent())
            }

            Transport.send(message)
            Log.d(TAG, "Email sent successfully to $recipientEmail")
            Result.success(true)
        } catch (e: Exception) {
            Log.e(TAG, "Failed to send email", e)
            Result.failure(e)
        }
    }
}