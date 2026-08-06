package com.motosos.driver.data.repository.di

import com.motosos.driver.data.repository.ContactRepositoryImpl
import com.motosos.driver.data.repository.EmergencyRepositoryImpl
import com.motosos.driver.data.repository.MonitorRepositoryImpl
import com.motosos.driver.data.repository.SessionRepositoryImpl
import com.motosos.driver.data.repository.TripRepositoryImpl
import com.motosos.driver.domain.repository.ContactRepository
import com.motosos.driver.domain.repository.EmergencyRepository
import com.motosos.driver.domain.repository.MonitorRepository
import com.motosos.driver.domain.repository.SessionRepository
import com.motosos.driver.domain.repository.TripRepository
import com.motosos.driver.domain.usecase.ActivateEmergencyUseCase
import com.motosos.driver.domain.usecase.CancelEmergencyUseCase
import com.motosos.driver.domain.usecase.GetEmergencyContactsUseCase
import com.motosos.driver.domain.usecase.ObserveEmergencyStateUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
interface RepositoryBindingModule {
    @Binds
    @Singleton
    fun bindEmergencyRepository(impl: EmergencyRepositoryImpl): EmergencyRepository

    @Binds
    fun bindContactRepository(impl: ContactRepositoryImpl): ContactRepository

    @Binds
    @Singleton
    fun bindTripRepository(impl: TripRepositoryImpl): TripRepository

    @Binds
    @Singleton
    fun bindMonitorRepository(impl: MonitorRepositoryImpl): MonitorRepository

    @Binds
    @Singleton
    fun bindSessionRepository(impl: SessionRepositoryImpl): SessionRepository
}

@Module
@InstallIn(SingletonComponent::class)
object UseCaseModule {
    @Provides
    fun provideActivateEmergencyUseCase(repository: EmergencyRepository) = ActivateEmergencyUseCase(repository)

    @Provides
    fun provideCancelEmergencyUseCase(repository: EmergencyRepository) = CancelEmergencyUseCase(repository)

    @Provides
    fun provideObserveEmergencyStateUseCase(repository: EmergencyRepository) = ObserveEmergencyStateUseCase(repository)

    @Provides
    fun provideGetEmergencyContactsUseCase(repository: ContactRepository) = GetEmergencyContactsUseCase(repository)
}
