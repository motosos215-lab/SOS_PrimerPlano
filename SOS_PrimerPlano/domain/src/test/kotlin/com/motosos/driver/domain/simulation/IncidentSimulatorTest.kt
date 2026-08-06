package com.motosos.driver.domain.simulation

import com.motosos.driver.domain.model.IncidentSeverity
import com.motosos.driver.domain.model.IncidentStatus
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.UserResponse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class IncidentSimulatorTest {

    private val simulator = IncidentSimulator(clock = { 42_000L })

    @Test
    fun `manual sos maps to manual sos type and critical severity`() {
        val incident = simulator.simulate(SimulationScenario.ManualSos, "trip-1")

        assertEquals(IncidentType.ManualSos, incident.type)
        assertEquals(IncidentSeverity.Critical, incident.severity)
        assertEquals(IncidentStatus.Detected, incident.status)
        assertEquals(UserResponse.None, incident.userResponse)
    }

    @Test
    fun `impact and fall scenarios are critical`() {
        assertEquals(
            IncidentSeverity.Critical,
            simulator.simulate(SimulationScenario.CriticalImpact, "trip-1").severity,
        )
        assertEquals(
            IncidentSeverity.Critical,
            simulator.simulate(SimulationScenario.FallWithImmobility, "trip-1").severity,
        )
    }

    @Test
    fun `pothole and false alarm are low severity`() {
        assertEquals(
            IncidentSeverity.Low,
            simulator.simulate(SimulationScenario.Pothole, "trip-1").severity,
        )
        assertEquals(
            IncidentSeverity.Low,
            simulator.simulate(SimulationScenario.FalseAlarm, "trip-1").severity,
        )
    }

    @Test
    fun `hard braking and no response are medium`() {
        assertEquals(
            IncidentSeverity.Medium,
            simulator.simulate(SimulationScenario.HardBraking, "trip-1").severity,
        )
        assertEquals(
            IncidentSeverity.Medium,
            simulator.simulate(SimulationScenario.UserNoResponse, "trip-1").severity,
        )
    }

    @Test
    fun `all accident scenarios produce a possible accident`() {
        val accidentScenarios = SimulationScenario.entries.filter { it != SimulationScenario.ManualSos }

        accidentScenarios.forEach { scenario ->
            assertEquals(
                "Escenario $scenario deberia ser PossibleAccident",
                IncidentType.PossibleAccident,
                simulator.simulate(scenario, "trip-1").type,
            )
        }
    }

    @Test
    fun `simulate keeps location and id uniqueness`() {
        val location = Location(latitude = 19.4, longitude = -99.1, accuracyMeters = 5f)

        val first = simulator.simulate(SimulationScenario.CriticalImpact, "trip-1", location)
        val second = simulator.simulate(SimulationScenario.CriticalImpact, "trip-1", location)

        assertEquals(location, first.location)
        assertEquals("trip-1", first.tripId)
        assertEquals(42_000L, first.occurredAt)
        assertEquals(first.id, second.id)
    }

    @Test
    fun `auto response resolves user scenarios`() {
        assertEquals(UserResponse.NeedHelp, simulator.autoResponseFor(SimulationScenario.UserNoResponse))
        assertEquals(UserResponse.ImOk, simulator.autoResponseFor(SimulationScenario.FalseAlarm))
        assertNull(simulator.autoResponseFor(SimulationScenario.CriticalImpact))
        assertNull(simulator.autoResponseFor(SimulationScenario.ManualSos))
    }
}
