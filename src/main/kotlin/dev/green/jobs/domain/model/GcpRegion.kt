package dev.green.jobs.domain.model

@JvmInline
value class GcpRegion(val value: String) {
    init {
        require(value.isNotBlank()) { "Region must not be blank" }
    }
}
