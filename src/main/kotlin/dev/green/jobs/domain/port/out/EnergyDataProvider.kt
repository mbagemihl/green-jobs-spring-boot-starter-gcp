package dev.green.jobs.domain.port.out

import dev.green.jobs.domain.model.EnergyMix
import dev.green.jobs.domain.model.GcpRegion

interface EnergyDataProvider {
    /**
     * Fetches the current energy mix for a given GCP region.
     */
    fun fetchEnergyMix(region: GcpRegion): EnergyMix
}
