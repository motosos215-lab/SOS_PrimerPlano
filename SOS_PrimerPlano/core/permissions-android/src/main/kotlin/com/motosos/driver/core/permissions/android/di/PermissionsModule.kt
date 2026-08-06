package com.motosos.driver.core.permissions.android.di

import android.content.Context
import com.motosos.driver.core.permissions.PermissionChecker
import com.motosos.driver.core.permissions.TripPermissionGate
import com.motosos.driver.core.permissions.android.AndroidPermissionChecker
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PermissionsModule {

    @Provides
    @Singleton
    fun providePermissionChecker(
        @ApplicationContext context: Context,
    ): PermissionChecker = AndroidPermissionChecker(context)

    @Provides
    fun provideTripPermissionGate(
        permissionChecker: PermissionChecker,
    ): TripPermissionGate = TripPermissionGate(permissionChecker)
}
