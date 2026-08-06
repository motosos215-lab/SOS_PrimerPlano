package com.motosos.driver.data.repository

import com.motosos.driver.data.network.datasource.TripRemoteDataSource
import com.motosos.driver.data.network.dto.CreateTripRequestDto
import com.motosos.driver.data.network.dto.FinalizeTripPayload
import com.motosos.driver.data.network.dto.FinalizeTripRequestDto
import com.motosos.driver.data.network.dto.IncidentCreatedPayload
import com.motosos.driver.data.network.dto.ReportIncidentRequestDto
import com.motosos.driver.data.network.dto.TripStartedPayload
import com.motosos.driver.domain.offline.QueuedEventType
import com.motosos.driver.domain.sync.QueuedEventSender
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

class QueuedEventSenderImpl(
    private val remoteDataSource: TripRemoteDataSource,
) : QueuedEventSender {

    private val json = Json { ignoreUnknownKeys = true }

    override suspend fun send(eventId: String, type: QueuedEventType, plainPayload: String): Boolean =
        try {
            when (type) {
                QueuedEventType.TripStarted -> sendTripStarted(plainPayload)
                QueuedEventType.IncidentCreated -> sendIncidentCreated(plainPayload)
                QueuedEventType.FinalizeTrip -> sendFinalizeTrip(plainPayload)
                else -> false
            }
        } catch (e: Exception) {
            false
        }

    private suspend fun sendTripStarted(plainPayload: String): Boolean {
        val data = json.decodeFromString<TripStartedPayload>(plainPayload)
        remoteDataSource.createTrip(
            CreateTripRequestDto(
                latitude = data.latitude,
                longitude = data.longitude,
                accuracyMeters = data.accuracyMeters,
                startedAt = data.startedAt,
            ),
        )
        return true
    }

    private suspend fun sendIncidentCreated(plainPayload: String): Boolean {
        val data = json.decodeFromString<IncidentCreatedPayload>(plainPayload)
        remoteDataSource.reportIncident(
            tripId = data.tripId,
            request = ReportIncidentRequestDto(
                type = data.type,
                severity = data.severity,
                latitude = data.latitude,
                longitude = data.longitude,
                accuracyMeters = data.accuracyMeters,
                occurredAt = data.timestamp,
            ),
        )
        return true
    }

    private suspend fun sendFinalizeTrip(plainPayload: String): Boolean {
        val data = json.decodeFromString<FinalizeTripPayload>(plainPayload)
        remoteDataSource.finalizeTrip(
            tripId = data.tripId,
            request = FinalizeTripRequestDto(
                latitude = data.latitude,
                longitude = data.longitude,
                accuracyMeters = data.accuracyMeters,
                distanceMeters = data.distanceMeters,
                durationSeconds = data.durationSeconds,
                finishedAt = data.finishedAt,
            ),
        )
        return true
    }
}
