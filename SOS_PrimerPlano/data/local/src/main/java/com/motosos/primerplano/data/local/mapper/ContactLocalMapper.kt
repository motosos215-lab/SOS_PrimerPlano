package com.motosos.driver.data.local.mapper

import com.motosos.driver.data.local.model.EmergencyContactEntity
import com.motosos.driver.domain.model.EmergencyContact

fun EmergencyContactEntity.toDomain() = EmergencyContact(
    id = id,
    displayName = displayName,
    phoneNumber = phoneNumber,
)
