package com.motosos.driver.domain.model

enum class MonitorLinkStatus {
    Pending,
    Linked,
    Revoked,
}

data class MonitorLink(
    val id: String,
    val bindingCode: String,
    val driverName: String,
    val driverPhone: String? = null,
    val linkedAt: Long,
    val status: MonitorLinkStatus = MonitorLinkStatus.Pending,
    val canCloseCases: Boolean = true,
)
