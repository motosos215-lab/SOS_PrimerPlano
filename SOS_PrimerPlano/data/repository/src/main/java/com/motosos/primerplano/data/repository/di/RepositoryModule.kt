package com.motosos.driver.data.repository.di

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.data.network.datasource.TripRemoteDataSource
import com.motosos.driver.data.repository.BackupRepositoryImpl
import com.motosos.driver.data.repository.AuditLogRepositoryImpl
import com.motosos.driver.data.repository.ContactPermissionRepositoryImpl
import com.motosos.driver.data.repository.ContactRepositoryImpl
import com.motosos.driver.data.repository.ConsentRepositoryImpl
import com.motosos.driver.data.repository.EmergencyRepositoryImpl
import com.motosos.driver.data.repository.MonitorRepositoryImpl
import com.motosos.driver.data.repository.OfflineQueueRepositoryImpl
import com.motosos.driver.data.repository.OfflineSyncCoordinatorImpl
import com.motosos.driver.data.repository.QueuedEventSenderImpl
import com.motosos.driver.data.repository.SessionRepositoryImpl
import com.motosos.driver.data.repository.TripRepositoryImpl
import com.motosos.driver.domain.repository.AuditLogRepository
import com.motosos.driver.domain.repository.BackupRepository
import com.motosos.driver.domain.repository.ContactPermissionRepository
import com.motosos.driver.domain.repository.ContactRepository
import com.motosos.driver.domain.repository.ConsentRepository
import com.motosos.driver.domain.repository.EmergencyRepository
import com.motosos.driver.domain.repository.MonitorRepository
import com.motosos.driver.domain.repository.OfflineQueueRepository
import com.motosos.driver.domain.repository.SessionRepository
import com.motosos.driver.domain.repository.TripRepository
import com.motosos.driver.domain.sync.OfflineSyncCoordinator
import com.motosos.driver.domain.sync.QueuedEventSender
import com.motosos.driver.domain.usecase.ActivateEmergencyUseCase
import com.motosos.driver.domain.usecase.CancelEmergencyUseCase
import com.motosos.driver.domain.usecase.GetEmergencyContactsUseCase
import com.motosos.driver.domain.usecase.ObserveEmergencyStateUseCase
import com.motosos.driver.domain.usecase.ObserveNetworkAvailabilityUseCase
import com.motosos.driver.domain.usecase.SimulateIncidentUseCase
import com.motosos.driver.domain.usecase.SyncPendingEventsUseCase
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Named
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
object RepositoryProvidersModule {
    private const val SESSION_DURATION_MILLIS = 30 * 60 * 1000L

    @Provides
    fun provideClock(): () -> Long = System::currentTimeMillis

    @Provides
    @Named("session_duration")
    fun provideSessionDurationMillis(): Long = SESSION_DURATION_MILLIS

    @Provides
    @Singleton
    fun provideConsentRepository(): ConsentRepository = ConsentRepositoryImpl()

    @Provides
    @Singleton
    fun provideContactPermissionRepository(): ContactPermissionRepository = ContactPermissionRepositoryImpl()

    @Provides
    @Singleton
    fun provideAuditLogRepository(): AuditLogRepository = AuditLogRepositoryImpl()

    @Provides
    @Singleton
    fun provideBackupRepository(cryptoManager: CryptoManager): BackupRepository =
        BackupRepositoryImpl(cryptoManager = cryptoManager)

    @Provides
    @Singleton
    fun provideOfflineQueueRepository(cryptoManager: CryptoManager): OfflineQueueRepository =
        OfflineQueueRepositoryImpl(cryptoManager = cryptoManager)

    @Provides
    @Singleton
    fun provideOfflineSyncCoordinator(
        queue: OfflineQueueRepository,
        sender: QueuedEventSender,
    ): OfflineSyncCoordinator = OfflineSyncCoordinatorImpl(
        queue = queue,
        sender = sender,
    )

    @Provides
    @Singleton
    fun provideQueuedEventSender(remoteDataSource: TripRemoteDataSource): QueuedEventSender =
        QueuedEventSenderImpl(remoteDataSource)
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

    @Provides
    fun provideSimulateIncidentUseCase(repository: TripRepository) = SimulateIncidentUseCase(repository)

    @Provides
    fun provideSyncPendingEventsUseCase(coordinator: OfflineSyncCoordinator) =
        SyncPendingEventsUseCase(coordinator)

    @Provides
    fun provideObserveNetworkAvailabilityUseCase(coordinator: OfflineSyncCoordinator) =
        ObserveNetworkAvailabilityUseCase(coordinator)
}
