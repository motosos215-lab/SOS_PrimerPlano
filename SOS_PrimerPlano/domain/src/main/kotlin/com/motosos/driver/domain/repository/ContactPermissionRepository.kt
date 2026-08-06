package com.motosos.driver.domain.repository

import com.motosos.driver.domain.privacy.ContactPermission
import kotlinx.coroutines.flow.Flow

interface ContactPermissionRepository {
    fun observePermissions(): Flow<List<ContactPermission>>

    suspend fun provisionContact(
        contactId: String,
        displayName: String? = null,
    ): ContactPermission

    suspend fun updatePermission(
        contactId: String,
        canViewLocation: Boolean? = null,
        canViewHistory: Boolean? = null,
        canCloseCases: Boolean? = null,
    ): ContactPermission

    suspend fun revokeContact(contactId: String): Boolean
}
