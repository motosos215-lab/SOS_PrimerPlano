package com.motosos.driver.data.network.interceptor

import okhttp3.logging.HttpLoggingInterceptor

object SafeLoggingInterceptor {
    fun create(isDebug: Boolean): HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
        redactHeader("Authorization")
        redactHeader("Cookie")
        level = if (isDebug) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
    }
}
