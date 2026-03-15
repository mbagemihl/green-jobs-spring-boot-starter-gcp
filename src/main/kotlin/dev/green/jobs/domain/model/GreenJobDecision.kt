package dev.green.jobs.domain.model

data class GreenJobDecision(
    val isAllowed: Boolean,
    val reason: String
) {
    companion object {
        fun allowed(reason: String) = GreenJobDecision(isAllowed = true, reason = reason)
        fun denied(reason: String) = GreenJobDecision(isAllowed = false, reason = reason)
    }
}
