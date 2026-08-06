package com.motosos.driver.domain.simulation

import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.IncidentSeverity
import com.motosos.driver.domain.model.IncidentStatus
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.UserResponse

class IncidentSimulator(
    private val clock: () -> Long = System::currentTimeMillis,
) {

    fun simulate(
        scenario: SimulationScenario,
        tripId: String,
        location: Location? = null,
    ): Incident = Incident(
        id = "sim-${clock()}-${tripId}",
        tripId = tripId,
        type = scenario.toIncidentType(),
        severity = scenario.toSeverity(),
        location = location,
        occurredAt = clock(),
        status = IncidentStatus.Detected,
        userResponse = UserResponse.None,
    )

    fun autoResponseFor(scenario: SimulationScenario): UserResponse? = when (scenario) {
        SimulationScenario.UserNoResponse -> UserResponse.NeedHelp
        SimulationScenario.FalseAlarm -> UserResponse.ImOk
        else -> null
    }
}

fun SimulationScenario.toIncidentType(): IncidentType = when (this) {
    SimulationScenario.ManualSos -> IncidentType.ManualSos
    else -> IncidentType.PossibleAccident
}

fun SimulationScenario.toSeverity(): IncidentSeverity = when (this) {
    SimulationScenario.Pothole,
    SimulationScenario.FalseAlarm,
    -> IncidentSeverity.Low

    SimulationScenario.HardBraking,
    SimulationScenario.UserNoResponse,
    -> IncidentSeverity.Medium

    SimulationScenario.FallWithImmobility,
    SimulationScenario.CriticalImpact,
    SimulationScenario.ManualSos,
    -> IncidentSeverity.Critical
}
