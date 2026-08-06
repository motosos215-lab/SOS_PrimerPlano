package com.motosos.driver.data.repository

import com.motosos.driver.data.network.datasource.EmergencyRemoteDataSource
import com.motosos.driver.data.network.dto.EmergencyRequestDto
import com.motosos.driver.data.network.dto.EmergencyResponseDto
import com.motosos.driver.domain.model.EmergencyStatus
import com.motosos.driver.domain.model.Location
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EmergencyRepositoryImplTest {

    @Test
    fun `initial state is idle`() = runTest {
        val repo = EmergencyRepositoryImpl(FakeEmergencyRemoteDataSource())

        val initial = repo.observeEmergency().first()

        assertEquals(EmergencyStatus.Idle, initial.status)
        assertNull(initial.location)
    }

    @Test
    fun `activate emergency exposes active state with location`() = runTest {
        val remote = FakeEmergencyRemoteDataSource(
            responses = mutableListOf(EmergencyResponseDto("emergency-1", "active")),
        )
        val repo = EmergencyRepositoryImpl(remote)
        val location = Location(latitude = 19.4, longitude = -99.1, accuracyMeters = 5f)

        val activated = repo.activateEmergency(location)

        assertEquals(EmergencyStatus.Active, activated.status)
        assertEquals(location, activated.location)
        assertEquals(19.4, remote.lastRequest?.latitude ?: 0.0, 0.0)
        assertEquals(EmergencyStatus.Active, repo.observeEmergency().first().status)
    }

    @Test
    fun `cancel emergency returns to cancelled preserving location`() = runTest {
        val remote = FakeEmergencyRemoteDataSource(
            responses = mutableListOf(
                EmergencyResponseDto("emergency-1", "active"),
                EmergencyResponseDto("emergency-1", "cancelled"),
            ),
        )
        val repo = EmergencyRepositoryImpl(remote)
        val location = Location(latitude = 19.4, longitude = -99.1, accuracyMeters = 5f)
        repo.activateEmergency(location)

        val cancelled = repo.cancelEmergency()

        assertEquals(EmergencyStatus.Cancelled, cancelled.status)
        assertEquals(location, cancelled.location)
        assertEquals(EmergencyStatus.Cancelled, repo.observeEmergency().first().status)
    }

    @Test
    fun `unknown status maps to idle`() = runTest {
        val remote = FakeEmergencyRemoteDataSource(
            responses = mutableListOf(EmergencyResponseDto("emergency-1", "unknown")),
        )
        val repo = EmergencyRepositoryImpl(remote)

        val activated = repo.activateEmergency(null)

        assertEquals(EmergencyStatus.Idle, activated.status)
    }

    private class FakeEmergencyRemoteDataSource(
        private val responses: MutableList<EmergencyResponseDto> = mutableListOf(),
    ) : EmergencyRemoteDataSource {
        var lastRequest: EmergencyRequestDto? = null

        override suspend fun activateEmergency(request: EmergencyRequestDto): EmergencyResponseDto {
            lastRequest = request
            return responses.removeAt(0)
        }

        override suspend fun cancelEmergency(): EmergencyResponseDto = responses.removeAt(0)
    }
}
