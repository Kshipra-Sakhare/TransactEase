package com.example.transact_ease.ui.activity

import javax.mail.Message
import javax.mail.Session
import javax.mail.Transport
import javax.mail.internet.InternetAddress
import javax.mail.internet.MimeMessage
import java.util.Properties

class EmailService {
    private val senderEmail = "your-email@gmail.com"  // Replace with your email
    private val senderPassword = "your-app-password"  // Replace with your app password

    fun sendOTP(recipientEmail: String, otp: String): Boolean {
        val props = Properties().apply {
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls.enable", "true")
            put("mail.smtp.host", "smtp.gmail.com")
            put("mail.smtp.port", "587")
        }

        return try {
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
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    fun sendResetEmail(recipientEmail: String, resetLink: String): Boolean {
        val props = Properties().apply {
            put("mail.smtp.auth", "true")
            put("mail.smtp.starttls.enable", "true")
            put("mail.smtp.host", "smtp.gmail.com")
            put("mail.smtp.port", "587")
        }

        return try {
            val session = Session.getInstance(props, object : javax.mail.Authenticator() {
                override fun getPasswordAuthentication() =
                    javax.mail.PasswordAuthentication(senderEmail, senderPassword)
            })

            val message = MimeMessage(session).apply {
                setFrom(InternetAddress(senderEmail))
                setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail))
                subject = "Password Reset Link"
                setText("""
                    Click the following link to reset your password:
                    $resetLink
                    
                    This link will expire in 24 hours.
                    If you didn't request this password reset, please ignore this email.
                    
                    Best regards,
                    APOS SmartCard Team
                """.trimIndent())
            }

            Transport.send(message)
            true
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}