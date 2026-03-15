package dev.green.jobs.config

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.bind.DefaultValue

@ConfigurationProperties(prefix = "green.jobs")
data class GreenJobsProperties(
    @DefaultValue("true")
    val enabled: Boolean = true,
    
    @DefaultValue("europe-west3")
    val gcpRegion: String = "europe-west3",
    
    @DefaultValue("50")
    val minimumRenewablePercentage: Int = 50,
    
    val api: ApiConfig = ApiConfig()
) {
    data class ApiConfig(
        @DefaultValue("https://api.example.green/v1/energy-mix")
        val url: String = "https://api.example.green/v1/energy-mix",
        
        val key: String? = null
    )
}
