package com.motosos.driver.data.repository.mapper

import com.motosos.driver.data.network.dto.EmergencyRequestDto
import com.motosos.driver.data.network.dto.EmergencyResponseDto
import com.motosos.driver.domain.model.Emergency
import com.motosos.driver.domain.model.EmergencyStatus
import com.motosos.driver.domain.model.Location

fun Location?.toRequestDto() = EmergencyRequestDto(
    latitude = this?.latitude,
    longitude = this?.longitude,
    accuracyMeters = this?.accuracyMeters,
)

fun EmergencyResponseDto.toDomain(location: Location?) = Emergency(
    id = id,
    status = when (status.lowercase()) {
        "active" -> EmergencyStatus.Active
        "cancelled" -> EmergencyStatus.Cancelled
        else -> EmergencyStatus.Idle
    },
    location = location,
)
