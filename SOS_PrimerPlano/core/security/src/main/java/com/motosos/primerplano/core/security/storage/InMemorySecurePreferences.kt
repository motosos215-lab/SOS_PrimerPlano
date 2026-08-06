package com.motosos.driver.core.security.storage

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InMemorySecurePreferences @Inject constructor() : SecurePreferences {
    private val values = MutableStateFlow<Map<String, String>>(emptyMap())

    override fun observeString(key: String): Flow<String?> = values.map { it[key] }

    override suspend fun getString(key: String): String? = values.value[key]

    override suspend fun putString(key: String, value: String) {
        values.value = values.value + (key to value)
    }

    override suspend fun remove(key: String) {
        values.value = values.value - key
    }

    override suspend fun clear() {
        values.value = emptyMap()
    }
}
