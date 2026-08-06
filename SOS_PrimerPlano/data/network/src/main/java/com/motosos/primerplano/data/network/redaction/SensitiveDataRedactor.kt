package com.motosos.driver.data.network.redaction

import javax.inject.Inject

class SensitiveDataRedactor @Inject constructor() {
    fun redact(value: String): String = if (value.isBlank()) value else "***REDACTED***"
}
