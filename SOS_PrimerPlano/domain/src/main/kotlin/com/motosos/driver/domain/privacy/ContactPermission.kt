package com.motosos.driver.domain.privacy

data class ContactPermission(
    val contactId: String,
    val displayName: String? = null,
    val canViewLocation: Boolean = false,
    val canViewHistory: Boolean = false,
    val canCloseCases: Boolean = false,
)
