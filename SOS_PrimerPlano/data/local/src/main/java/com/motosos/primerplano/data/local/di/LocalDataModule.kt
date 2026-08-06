package com.motosos.driver.data.local.di

import com.motosos.driver.data.local.datasource.ContactLocalDataSource
import com.motosos.driver.data.local.datasource.ContactLocalDataSourceImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
interface LocalDataModule {
    @Binds
    fun bindContactLocalDataSource(impl: ContactLocalDataSourceImpl): ContactLocalDataSource
}
