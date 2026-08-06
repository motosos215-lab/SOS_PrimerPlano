package com.motosos.driver.service.monitoring.di

import android.content.Context
import com.motosos.driver.core.permissions.TripPermissionGate
import com.motosos.driver.domain.device.DeviceStatusProvider
import com.motosos.driver.domain.repository.ContactRepository
import com.motosos.driver.domain.trip.RuntimePermissionValidator
import com.motosos.driver.domain.trip.TripReadinessValidator
import com.motosos.driver.service.monitoring.AndroidDeviceStatusProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DeviceStatusModule {

    @Provides
    @Singleton
    fun provideDeviceStatusProvider(
        @ApplicationContext context: Context,
    ): DeviceStatusProvider = AndroidDeviceStatusProvider(context)

    @Provides
    fun provideRuntimePermissionValidator(
        tripPermissionGate: TripPermissionGate,
    ): RuntimePermissionValidator =
        RuntimePermissionValidator { tripPermissionGate.validateForTripStart().isEmpty() }

    @Provides
    fun provideTripReadinessValidator(
        permissionValidator: RuntimePermissionValidator,
        deviceStatusProvider: DeviceStatusProvider,
        contactRepository: ContactRepository,
    ): TripReadinessValidator = TripReadinessValidator(
        permissionValidator = permissionValidator,
        deviceStatusProvider = deviceStatusProvider,
        contactRepository = contactRepository,
        minBatteryPercent = MIN_BATTERY_PERCENT,
    )

    private const val MIN_BATTERY_PERCENT = 15
}
