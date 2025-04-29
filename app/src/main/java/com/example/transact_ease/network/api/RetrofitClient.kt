package com.example.transact_ease.network.api

import android.content.Context
import android.util.Log
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {
    const val BASE_URL = "http://13.201.218.178:7170/"
    private const val TAG = "RetrofitClient"

    private var retrofit: Retrofit? = null
    private var authenticator: TokenAuthenticator? = null

    fun initialize(context: Context) {
        authenticator = TokenAuthenticator(context.applicationContext)

        val okHttpClient = OkHttpClient.Builder()
            .authenticator(authenticator!!)
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .build()

        retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val instance: ApiInterface
        get() {
            if (retrofit == null) {
                Log.e(TAG, "RetrofitClient not initialized. Using default implementation without token refresh")
                return Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ApiInterface::class.java)
            }
            return retrofit!!.create(ApiInterface::class.java)
        }
}
