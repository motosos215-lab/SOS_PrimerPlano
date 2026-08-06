package com.motosos.driver.core.security.di

import com.motosos.driver.core.security.storage.EncryptedSecurePreferences
import com.motosos.driver.core.security.storage.SecurePreferences
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface SecurityModule {
    @Binds
    @Singleton
    fun bindSecurePreferences(impl: EncryptedSecurePreferences): SecurePreferences
}
