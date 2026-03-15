package dev.green.jobs.config

import dev.green.jobs.adapter.out.web.RestEnergyDataAdapter
import dev.green.jobs.application.aop.GreenJobAspect
import dev.green.jobs.application.batch.GreenJobExecutionListener
import dev.green.jobs.domain.model.GcpRegion
import dev.green.jobs.domain.port.`in`.GreenJobCheckerUseCase
import dev.green.jobs.domain.port.out.EnergyDataProvider
import dev.green.jobs.domain.service.GreenJobCheckerService
import org.springframework.boot.autoconfigure.AutoConfiguration
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.web.client.RestTemplateBuilder
import org.springframework.context.annotation.Bean
import org.springframework.web.client.RestTemplate

@AutoConfiguration
@EnableConfigurationProperties(GreenJobsProperties::class)
@ConditionalOnProperty(prefix = "green.jobs", name = ["enabled"], matchIfMissing = true)
class GreenJobsAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    fun energyDataProvider(
        properties: GreenJobsProperties,
        restTemplateBuilder: RestTemplateBuilder
    ): EnergyDataProvider {
        val restTemplate: RestTemplate = restTemplateBuilder.build()
        return RestEnergyDataAdapter(
            restTemplate = restTemplate,
            apiUrl = properties.api.url,
            apiKey = properties.api.key
        )
    }

    @Bean
    @ConditionalOnMissingBean
    fun greenJobCheckerUseCase(energyDataProvider: EnergyDataProvider): GreenJobCheckerUseCase {
        return GreenJobCheckerService(energyDataProvider)
    }

    @Bean
    @ConditionalOnMissingBean
    fun greenJobExecutionListener(
        properties: GreenJobsProperties,
        greenJobCheckerUseCase: GreenJobCheckerUseCase
    ): GreenJobExecutionListener {
        return GreenJobExecutionListener(
            greenJobCheckerUseCase = greenJobCheckerUseCase,
            region = GcpRegion(properties.gcpRegion),
            minRenewablePercentage = properties.minimumRenewablePercentage
        )
    }

    @Bean
    @ConditionalOnMissingBean
    @ConditionalOnClass(org.aspectj.lang.annotation.Aspect::class)
    fun greenJobAspect(
        properties: GreenJobsProperties,
        greenJobCheckerUseCase: GreenJobCheckerUseCase
    ): GreenJobAspect {
        return GreenJobAspect(
            greenJobCheckerUseCase = greenJobCheckerUseCase,
            region = GcpRegion(properties.gcpRegion),
            minRenewablePercentage = properties.minimumRenewablePercentage
        )
    }
}
