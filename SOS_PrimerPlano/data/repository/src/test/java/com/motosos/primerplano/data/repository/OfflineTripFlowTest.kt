package com.motosos.driver.data.repository

import com.motosos.driver.core.security.crypto.CryptoManager
import com.motosos.driver.core.security.crypto.EncryptionResult
import com.motosos.driver.data.network.datasource.TripRemoteDataSource
import com.motosos.driver.data.network.dto.CreateTripRequestDto
import com.motosos.driver.data.network.dto.FinalizeTripRequestDto
import com.motosos.driver.data.network.dto.IncidentResponseDto
import com.motosos.driver.data.network.dto.ReportIncidentRequestDto
import com.motosos.driver.data.network.dto.ResolveIncidentRequestDto
import com.motosos.driver.data.network.dto.TripResponseDto
import com.motosos.driver.domain.model.IncidentType
import com.motosos.driver.domain.model.Location
import com.motosos.driver.domain.model.TripStats
import com.motosos.driver.domain.offline.QueuedStatus
import com.motosos.driver.domain.sync.RetryPolicy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfflineTripFlowTest {

    @Test
    fun `incident and finalize are queued offline and delivered when back online`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val queue = OfflineQueueRepositoryImpl(FakeCryptoManager())
        val repo = TripRepositoryImpl(remote, queue)
        val coordinator = OfflineSyncCoordinatorImpl(
            queue = queue,
            sender = QueuedEventSenderImpl(remote),
            retryPolicy = RetryPolicy(maxAttempts = 3),
            initialNetworkAvailable = false,
        )

        repo.createTrip(location())
        remote.failRequests = true
        val incident = repo.reportIncident(IncidentType.PossibleAccident, location())
        repo.publishTripStats(TripStats(distanceMeters = 250.0))
        val finished = repo.finalizeTrip(location())

        assertTrue(incident.id.startsWith("inc-"))
        assertEquals(2, queue.size())
        assertEquals(2, coordinator.syncNow().skipped)

        remote.failRequests = false
        coordinator.setNetworkAvailable(true)
        val result = coordinator.syncNow()

        assertEquals(2, result.sent)
        assertEquals("trip-1", remote.lastReportTripId)
        assertEquals("trip-1", remote.lastFinalizeTripId)
        assertEquals(250.0, remote.lastFinalizeRequest?.distanceMeters ?: -1.0, 0.0)
        assertTrue(queue.observeAll().first().all { it.status == QueuedStatus.Sent })
    }

    @Test
    fun `queued events are retried until they succeed`() = runTest {
        val remote = FakeTripRemoteDataSource()
        val queue = OfflineQueueRepositoryImpl(FakeCryptoManager())
        val repo = TripRepositoryImpl(remote, queue)
        val coordinator = OfflineSyncCoordinatorImpl(
            queue = queue,
            sender = QueuedEventSenderImpl(remote),
            retryPolicy = RetryPolicy(maxAttempts = 5),
        )

        repo.createTrip(location())
        remote.failRequests = true
        repo.reportIncident(IncidentType.PossibleAccident, location())

        val first = coordinator.syncNow()
        assertEquals(1, first.failed)

        remote.failRequests = false
        val second = coordinator.syncNow()

        assertEquals(1, second.sent)
        assertEquals(0, second.skipped)
        assertEquals("trip-1", remote.lastReportTripId)
    }

    private fun location() = Location(latitude = 19.4, longitude = -99.1, accuracyMeters = 5f)

    private class FakeCryptoManager : CryptoManager {
        override suspend fun encrypt(plainText: String): EncryptionResult =
            EncryptionResult(cipherText = plainText.reversed(), initializationVector = "iv-1")

        override suspend fun decrypt(result: EncryptionResult): String =
            result.cipherText.reversed()
    }

    private class FakeTripRemoteDataSource : TripRemoteDataSource {
        var failRequests: Boolean = false
        var lastReportTripId: String? = null
        var lastFinalizeTripId: String? = null
        var lastFinalizeRequest: FinalizeTripRequestDto? = null
        private var reportCount = 0

        override suspend fun createTrip(request: CreateTripRequestDto): TripResponseDto =
            TripResponseDto("trip-1", "active", 1000L)

        override suspend fun finalizeTrip(tripId: String, request: FinalizeTripRequestDto): TripResponseDto {
            if (failRequests) error("sin red")
            lastFinalizeTripId = tripId
            lastFinalizeRequest = request
            return TripResponseDto("trip-1", "finished", 1000L, finishedAt = request.finishedAt, distanceMeters = request.distanceMeters)
        }

        override suspend fun getTrips(): List<TripResponseDto> = emptyList()

        override suspend fun reportIncident(tripId: String, request: ReportIncidentRequestDto): IncidentResponseDto {
            if (failRequests) error("sin red")
            lastReportTripId = tripId
            reportCount++
            return IncidentResponseDto(
                id = "inc-$reportCount",
                tripId = tripId,
                type = request.type,
                severity = request.severity,
                status = "detected",
                occurredAt = request.occurredAt,
            )
        }

        override suspend fun resolveIncident(incidentId: String, request: ResolveIncidentRequestDto): IncidentResponseDto =
            IncidentResponseDto(
                id = incidentId,
                tripId = "trip-1",
                type = "possible_accident",
                severity = "critical",
                status = "confirmed",
                occurredAt = 2000L,
            )
    }
}
