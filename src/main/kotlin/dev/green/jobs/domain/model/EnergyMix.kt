package dev.green.jobs.domain.model

data class EnergyMix(
    val region: GcpRegion,
    val renewablePercentage: Int
) {
    init {
        require(renewablePercentage in 0..100) { "Renewable percentage must be between 0 and 100" }
    }

    fun isGreen(threshold: Int): Boolean {
        return renewablePercentage >= threshold
    }
}
