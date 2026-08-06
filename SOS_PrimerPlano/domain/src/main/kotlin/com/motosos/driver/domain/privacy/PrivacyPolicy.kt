package com.motosos.driver.domain.privacy

data class PrivacyPolicy(
    val version: String,
    val minimumRequiredData: List<String>,
    val retainedUntilCancel: Boolean = true,
)

object DefaultPrivacyPolicy {
    val current = PrivacyPolicy(
        version = "1.0",
        minimumRequiredData = listOf(
            "Ubicacion solo durante viaje activo",
            "Telefono del conductor para contacto de emergencia",
            "Tipo y severidad del incidente",
            "Hora del incidente",
            "Respuesta del usuario",
        ),
    )
}

object SensingPolicy {
    private val requiredForSensing = setOf(
        ConsentType.Location,
        ConsentType.Notifications,
        ConsentType.Sensors,
    )

    fun isSensingEnabled(tripActive: Boolean, consents: List<UserConsent>): Boolean {
        if (!tripActive) return false
        val granted = consents
            .filter { it.status == ConsentStatus.Granted }
            .map { it.type }
            .toSet()
        return requiredForSensing.all { it in granted }
    }
}
