package com.example.transact_ease.network.api

import android.content.Context
import android.content.Intent
import android.util.Log
import com.example.transact_ease.data.model.JWT_Token.JwtRequest
import com.example.transact_ease.data.model.JWT_Token.TokenResponse
import com.example.transact_ease.ui.activities.LoginActivity
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// 1. Create a TokenAuthenticator to handle 401 errors
class TokenAuthenticator(private val context: Context) : Authenticator {

    companion object {
        private const val TAG = "TokenAuthenticator"
    }

    override fun authenticate(route: Route?, response: Response): Request? {
        // If we already tried to refresh the token, don't try again to avoid infinite loops
        if (response.request.header("Authorization-Refreshed") != null) {
            return null
        }

        Log.d(TAG, "Received 401 Unauthorized error, attempting to refresh token")

        // Try to get a new token
        val newToken = refreshToken()

        // If we couldn't get a new token, return null to indicate authentication failure
        if (newToken == null) {
            Log.e(TAG, "Failed to refresh token")

            // Navigate back to login screen from any activity
            val intent = Intent(context, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            context.startActivity(intent)

            return null
        }

        // Add a header to indicate this request has gone through the refresh process
        return response.request.newBuilder()
            .header("Authorization", "Bearer $newToken")
            .header("Authorization-Refreshed", "true")
            .build()
    }

    private fun refreshToken(): String? {
        return runBlocking {
            try {
                val request = JwtRequest("admin", "aDm1n") // Use your credentials here

                // Create a temporary API service to get a new token
                val tempRetrofit = Retrofit.Builder()
                    .baseUrl(RetrofitClient.BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                val tempService = tempRetrofit.create(ApiInterface::class.java)

                // Execute the request in a coroutine context
                val response = tempService.getJwtToken(request)

                if (response.token.isNotEmpty()) {
                    saveToken(response.token)
                    Log.d(TAG, "Token refresh successful")
                    response.token
                } else {
                    Log.e(TAG, "Token refresh failed: Empty token")
                    null
                }
            } catch (e: Exception) {
                Log.e(TAG, "Token refresh exception: ${e.message}")
                null
            }
        }
    }

    private fun saveToken(token: String) {
        val sharedPref = context.getSharedPreferences("AuthPrefs", Context.MODE_PRIVATE)
        sharedPref.edit().putString("JWT_TOKEN", token).apply()
    }
}