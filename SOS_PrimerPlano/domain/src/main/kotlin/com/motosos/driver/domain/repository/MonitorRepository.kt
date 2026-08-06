package com.motosos.driver.domain.repository

import com.motosos.driver.domain.model.MonitorAlert
import com.motosos.driver.domain.model.MonitorLink
import com.motosos.driver.domain.model.MonitorLogEntry
import kotlinx.coroutines.flow.Flow

interface MonitorRepository {
    fun observeLink(): Flow<MonitorLink?>

    suspend fun linkWithCode(bindingCode: String): MonitorLink

    suspend fun revokeLink(): MonitorLink?

    fun observeAlerts(): Flow<List<MonitorAlert>>

    suspend fun refreshAlerts()

    suspend fun acknowledgeAlert(alertId: String): MonitorAlert

    fun observeIncidentLog(alertId: String): Flow<List<MonitorLogEntry>>

    suspend fun closeIncident(alertId: String): MonitorAlert
}
