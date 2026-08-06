package com.motosos.driver.data.network.interceptor

import com.motosos.driver.core.security.storage.SecurePreferences
import com.motosos.driver.core.security.storage.SecureSessionKeys
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject

class AuthenticationInterceptor @Inject constructor(
    private val securePreferences: SecurePreferences,
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val accessToken = runBlocking {
            securePreferences.getString(SecureSessionKeys.ACCESS_TOKEN)
        }

        val request = if (accessToken.isNullOrBlank()) {
            chain.request()
        } else {
            chain.request()
                .newBuilder()
                .header("Authorization", "Bearer $accessToken")
                .build()
        }

        return chain.proceed(request)
    }
}
