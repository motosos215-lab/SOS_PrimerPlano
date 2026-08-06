package com.motosos.driver.data.network.di

import com.motosos.driver.data.network.NetworkConstants
import com.motosos.driver.data.network.api.EmergencyApi
import com.motosos.driver.data.network.api.TripApi
import com.motosos.driver.data.network.datasource.EmergencyRemoteDataSource
import com.motosos.driver.data.network.datasource.EmergencyRemoteDataSourceImpl
import com.motosos.driver.data.network.datasource.TripRemoteDataSource
import com.motosos.driver.data.network.datasource.TripRemoteDataSourceImpl
import com.motosos.driver.data.network.interceptor.AuthenticationInterceptor
import com.motosos.driver.data.network.interceptor.SafeLoggingInterceptor
import com.motosos.driver.data.network.interceptor.SecurityHeadersInterceptor
import com.motosos.driver.data.network.pinning.CertificatePin
import com.motosos.driver.data.network.pinning.CertificatePinnerFactory
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface NetworkBindingsModule {
    @Binds
    fun bindEmergencyRemoteDataSource(impl: EmergencyRemoteDataSourceImpl): EmergencyRemoteDataSource

    @Binds
    fun bindTripRemoteDataSource(impl: TripRemoteDataSourceImpl): TripRemoteDataSource
}

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides
    @Singleton
    fun provideJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        authenticationInterceptor: AuthenticationInterceptor,
        securityHeadersInterceptor: SecurityHeadersInterceptor,
        certificatePinnerFactory: CertificatePinnerFactory,
    ): OkHttpClient {
        val certificatePinner = certificatePinnerFactory.create(
            listOf(
                CertificatePin(NetworkConstants.API_HOST, "sha256/AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA="),
                CertificatePin(NetworkConstants.API_HOST, "sha256/BBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBBB="),
            )
        )

        return OkHttpClient.Builder()
            .certificatePinner(certificatePinner)
            .addInterceptor(securityHeadersInterceptor)
            .addInterceptor(authenticationInterceptor)
            .addInterceptor(SafeLoggingInterceptor.create(isDebug = false))
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(json: Json, okHttpClient: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(NetworkConstants.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides
    @Singleton
    fun provideEmergencyApi(retrofit: Retrofit): EmergencyApi = retrofit.create(EmergencyApi::class.java)

    @Provides
    @Singleton
    fun provideTripApi(retrofit: Retrofit): TripApi = retrofit.create(TripApi::class.java)
}
