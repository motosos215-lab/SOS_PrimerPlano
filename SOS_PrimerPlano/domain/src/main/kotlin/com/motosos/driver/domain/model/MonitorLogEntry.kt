package com.motosos.driver.domain.model

data class MonitorLogEntry(
    val id: String,
    val alertId: String,
    val message: String,
    val occurredAt: Long,
)
