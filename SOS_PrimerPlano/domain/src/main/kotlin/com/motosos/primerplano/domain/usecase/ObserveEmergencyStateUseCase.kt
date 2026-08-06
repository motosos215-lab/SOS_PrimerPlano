package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.repository.EmergencyRepository

class ObserveEmergencyStateUseCase(
    private val repository: EmergencyRepository,
) {
    operator fun invoke() = repository.observeEmergency()
}
