package com.motosos.driver.core.security.di

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.core.security.crypto.CryptoManagerImpl
import com.motosos.driver.core.security.crypto.KeyStoreProvider
import com.motosos.driver.core.security.crypto.KeyStoreProviderImpl
import com.motosos.driver.core.security.crypto.OtpGenerator
import com.motosos.driver.core.security.crypto.PasswordHasher
import com.motosos.driver.core.security.storage.EncryptedSecurePreferences
import com.motosos.driver.core.security.storage.SecurePreferences
import com.motosos.driver.core.security.util.RateLimiter
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface SecurityModule {
    @Binds
    @Singleton
    fun bindSecurePreferences(impl: EncryptedSecurePreferences): SecurePreferences

    @Binds
    @Singleton
    fun bindKeyStoreProvider(impl: KeyStoreProviderImpl): KeyStoreProvider

    @Binds
    @Singleton
    fun bindCryptoManager(impl: CryptoManagerImpl): CryptoManager
}

@Module
@InstallIn(SingletonComponent::class)
object SecurityProvidersModule {
    @Provides
    @Singleton
    fun providePasswordHasher(): PasswordHasher = PasswordHasher()

    @Provides
    @Singleton
    fun provideOtpGenerator(): OtpGenerator = OtpGenerator()

    @Provides
    @Singleton
    fun provideRateLimiter(): RateLimiter = RateLimiter()
}
