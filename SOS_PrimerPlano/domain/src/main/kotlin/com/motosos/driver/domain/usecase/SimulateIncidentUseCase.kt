package com.motosos.driver.domain.usecase

import com.motosos.driver.domain.model.Incident
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.repository.TripRepository
import com.motosos.driver.domain.simulation.IncidentSimulator
import com.motosos.driver.domain.simulation.SimulationScenario
import kotlinx.coroutines.flow.first

class SimulateIncidentUseCase(
    private val tripRepository: TripRepository,
    private val simulator: IncidentSimulator = IncidentSimulator(),
) {

    suspend operator fun invoke(
        scenario: SimulationScenario,
        location: Location?,
    ): Incident {
        val trip = tripRepository.observeActiveTrip().first() ?: tripRepository.createTrip(location)
        val simulated = simulator.simulate(scenario, trip.id, location)
        val reported = tripRepository.reportIncident(
            type = simulated.type,
            location = location,
            severity = simulated.severity,
        )
        simulator.autoResponseFor(scenario)?.let { response ->
            return tripRepository.resolveIncident(reported.id, response)
        }
        return reported
    }
}
