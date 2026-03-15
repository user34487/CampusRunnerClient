package com.example.campusrunner.data.source.remote

import com.example.campusrunner.util.UserInfoUtil
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 获取 "No-Auth" 标记
        val noAuthFlag = originalRequest.header("No-Auth")

        val builder = originalRequest.newBuilder()

        if (noAuthFlag != null) {
            // 登录注册接口不需要请求头，移除判断用请求头
            builder.removeHeader("No-Auth")
        } else {
            // 业务接口需要 Token 请求头
            val token = UserInfoUtil.getToken()

            if (!token.isNullOrEmpty()) {
                builder.addHeader("token", token)
            }
        }

        return chain.proceed(builder.build())
    }
}