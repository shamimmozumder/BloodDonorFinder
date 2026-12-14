
package com.sslwireless.blooddonorfinder.network

import com.sslwireless.blooddonorfinder.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.Interceptor
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitInstance {

    private const val BASE_URL =
        "https://hris.sslwireless.com/api/v1/"

    private val authInterceptor = Interceptor { chain ->

        val request = chain.request()
            .newBuilder()
            .header(
                "Authorization",
                "Bearer ${BuildConfig.API_KEY}"
            )
            .build()

        chain.proceed(request)
    }

    private val loggingInterceptor =
        HttpLoggingInterceptor().apply {

            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BASIC
            } else {
                HttpLoggingInterceptor.Level.NONE
            }

            redactHeader("Authorization")
        }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(loggingInterceptor)
        .build()

    val api: DonorApi by lazy {

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(DonorApi::class.java)
    }
}
