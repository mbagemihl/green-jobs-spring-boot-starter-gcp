package dev.green.jobs.domain.service

import dev.green.jobs.domain.model.EnergyMix
import dev.green.jobs.domain.model.GcpRegion
import dev.green.jobs.domain.port.out.EnergyDataProvider
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class GreenJobCheckerServiceTest {

    private val energyDataProvider = mockk<EnergyDataProvider>()
    private val service = GreenJobCheckerService(energyDataProvider)

    @Test
    fun `should allow job execution when renewable percentage meets threshold`() {
        // Arrange
        val region = GcpRegion("europe-west3")
        val minRenewablePercentage = 50
        every { energyDataProvider.fetchEnergyMix(region) } returns EnergyMix(region, 55)

        // Act
        val decision = service.checkJobExecution(region, minRenewablePercentage)

        // Assert
        assertTrue(decision.isAllowed)
        assertEquals("Energy mix is green (55% >= 50%) in region europe-west3", decision.reason)
    }

    @Test
    fun `should deny job execution when renewable percentage is below threshold`() {
        // Arrange
        val region = GcpRegion("europe-west3")
        val minRenewablePercentage = 50
        every { energyDataProvider.fetchEnergyMix(region) } returns EnergyMix(region, 49)

        // Act
        val decision = service.checkJobExecution(region, minRenewablePercentage)

        // Assert
        assertFalse(decision.isAllowed)
        assertEquals("Energy mix is not green enough (49% < 50%) in region europe-west3", decision.reason)
    }
}
