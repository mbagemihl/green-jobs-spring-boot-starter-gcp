package dev.green.jobs.domain.port.`in`

import dev.green.jobs.domain.model.GcpRegion
import dev.green.jobs.domain.model.GreenJobDecision

interface GreenJobCheckerUseCase {
    /**
     * Determines whether a non-critical job is allowed to run based on the
     * current renewable energy share in the specified GCP region.
     *
     * @param region The GCP region where the job will run.
     * @param minRenewablePercentage The minimum required percentage of renewable energy (0-100).
     */
    fun checkJobExecution(region: GcpRegion, minRenewablePercentage: Int): GreenJobDecision
}
