package com.motosos.driver.data.network.pinning

data class CertificatePin(
    val host: String,
    val sha256Pin: String,
)
