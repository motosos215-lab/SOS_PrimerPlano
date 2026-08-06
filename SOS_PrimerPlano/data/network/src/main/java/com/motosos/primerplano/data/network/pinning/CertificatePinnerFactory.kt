package com.motosos.driver.data.network.pinning

import okhttp3.CertificatePinner
import javax.inject.Inject

class CertificatePinnerFactory @Inject constructor() {
    fun create(pins: List<CertificatePin>): CertificatePinner {
        val builder = CertificatePinner.Builder()
        pins.forEach { pin -> builder.add(pin.host, pin.sha256Pin) }
        return builder.build()
    }
}
