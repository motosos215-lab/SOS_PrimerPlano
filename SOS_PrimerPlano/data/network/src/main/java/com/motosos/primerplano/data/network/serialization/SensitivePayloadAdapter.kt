package com.motosos.driver.data.network.serialization

import com.motosos.driver.data.network.redaction.SensitiveDataRedactor
import javax.inject.Inject

class SensitivePayloadAdapter @Inject constructor(
    private val redactor: SensitiveDataRedactor,
) {
    fun forLog(value: String): String = redactor.redact(value)
}
