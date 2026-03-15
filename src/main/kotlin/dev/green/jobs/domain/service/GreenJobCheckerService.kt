package dev.green.jobs.domain.service

import dev.green.jobs.domain.model.GcpRegion
import dev.green.jobs.domain.model.GreenJobDecision
import dev.green.jobs.domain.port.`in`.GreenJobCheckerUseCase
import dev.green.jobs.domain.port.out.EnergyDataProvider

class GreenJobCheckerService(
    private val energyDataProvider: EnergyDataProvider
) : GreenJobCheckerUseCase {

    override fun checkJobExecution(region: GcpRegion, minRenewablePercentage: Int): GreenJobDecision {
        val energyMix = energyDataProvider.fetchEnergyMix(region)
        
        return if (energyMix.isGreen(minRenewablePercentage)) {
            GreenJobDecision.allowed(
                "Energy mix is green (${energyMix.renewablePercentage}% >= $minRenewablePercentage%) in region ${region.value}"
            )
        } else {
            GreenJobDecision.denied(
                "Energy mix is not green enough (${energyMix.renewablePercentage}% < $minRenewablePercentage%) in region ${region.value}"
            )
        }
    }
}
