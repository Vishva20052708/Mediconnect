package com.example.medi_connect.API

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private val AUTH = "Basic " + android.util.Base64.encodeToString(
        "root:Vishva@1234".toByteArray(),
        android.util.Base64.NO_WRAP
    )

    // Use emulator-friendly address
   // private const val BASE_URL = "http://10.0.2.2:8080/api/mediconnect/"

    private const val BASE_URL = "http://192.168.142.118:8080/api/mediconnect/"


    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor { chain ->
            val original = chain.request()
            val request = original.newBuilder()
                .addHeader("Authorization", AUTH)
                .method(original.method(), original.body())
                .build()
            chain.proceed(request)
        }.build()

    val instance: api by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .client(okHttpClient)
            .build()

        retrofit.create(api::class.java)
    }
}
