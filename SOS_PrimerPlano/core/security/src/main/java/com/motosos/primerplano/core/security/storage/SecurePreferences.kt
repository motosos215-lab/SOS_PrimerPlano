package com.motosos.driver.core.security.storage

import kotlinx.coroutines.flow.Flow

interface SecurePreferences {
    fun observeString(key: String): Flow<String?>
    suspend fun getString(key: String): String?
    suspend fun putString(key: String, value: String)
    suspend fun remove(key: String)
    suspend fun clear()
}
