package com.motosos.driver.data.repository

import com.motosos.driver.domain.model.MonitorLink
import com.motosos.driver.domain.model.MonitorLinkStatus
import com.motosos.driver.domain.repository.MonitorRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MonitorRepositoryImpl @Inject constructor() : MonitorRepository {

    private val link = MutableStateFlow<MonitorLink?>(null)

    override fun observeLink(): Flow<MonitorLink?> = link.asStateFlow()

    override suspend fun linkWithCode(bindingCode: String): MonitorLink {
        val normalized = bindingCode.trim()
        require(normalized.isNotBlank()) { "El codigo de vinculacion no puede estar vacio" }
        val created = MonitorLink(
            id = "link-${System.currentTimeMillis()}",
            bindingCode = normalized,
            driverName = DEMO_DRIVER_NAME,
            driverPhone = DEMO_DRIVER_PHONE,
            linkedAt = System.currentTimeMillis(),
            status = MonitorLinkStatus.Linked,
        )
        link.value = created
        return created
    }

    override suspend fun revokeLink(): MonitorLink? {
        val current = link.value ?: return null
        val revoked = current.copy(status = MonitorLinkStatus.Revoked)
        link.value = null
        return revoked
    }

    private companion object {
        const val DEMO_DRIVER_NAME = "Conductor de prueba"
        const val DEMO_DRIVER_PHONE = "+52 55 0000 0000"
    }
}
