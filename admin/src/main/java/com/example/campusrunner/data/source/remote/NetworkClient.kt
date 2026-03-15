package com.example.campusrunner.data.source.remote

import com.example.campusrunner.util.UrlUtil
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object NetworkClient {

    // 配置 OkHttp
    private val okHttpClient by lazy {
        // 日志拦截器
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(AuthInterceptor())
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    // 配置 retrofit
    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(UrlUtil.getUrl())
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // 对外暴露唯一 ApiService 实例
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}