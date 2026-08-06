package com.motosos.driver.domain.offline

data class Backup(
    val createdAt: Long,
    val encryptedContent: String,
)
