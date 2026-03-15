package dev.green.jobs.adapter.out.web

import dev.green.jobs.domain.model.EnergyMix
import dev.green.jobs.domain.model.GcpRegion
import dev.green.jobs.domain.port.out.EnergyDataProvider
import org.slf4j.LoggerFactory
import org.springframework.web.client.RestTemplate

class RestEnergyDataAdapter(
    private val restTemplate: RestTemplate,
    private val apiUrl: String,
    private val apiKey: String?
) : EnergyDataProvider {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun fetchEnergyMix(region: GcpRegion): EnergyMix {
        // A simple generic implementation assuming an API endpoint taking the region and returning
        // a JSON with a "renewablePercentage" field. E.g.: {"region": "europe-west3", "renewablePercentage": 85}
        // In reality, each API (like ElectricityMaps vs WattTime) has a different schema, 
        // so this is a simplified example that maps to the domain.
        
        val url = "$apiUrl?region=${region.value}"
        log.debug("Fetching energy mix from {}", url)
        
        try {
            // Apply API key header if needed using a RestTemplate interceptor or explicit HttpEntity
            val response = restTemplate.getForObject(url, EnergyApiResponse::class.java)
                ?: throw IllegalStateException("Received null response from energy API")
            
            return EnergyMix(region, response.renewablePercentage)
        } catch (ex: Exception) {
            log.error("Failed to fetch energy mix for region {}", region.value, ex)
            throw ex
        }
    }

    private data class EnergyApiResponse(
        val region: String,
        val renewablePercentage: Int
    )
}
