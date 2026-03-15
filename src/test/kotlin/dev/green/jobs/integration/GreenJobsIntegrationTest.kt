package dev.green.jobs.integration

import com.github.tomakehurst.wiremock.client.WireMock.*
import com.github.tomakehurst.wiremock.junit5.WireMockTest
import dev.green.jobs.application.annotation.GreenJob
import dev.green.jobs.config.GreenJobsAutoConfiguration
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.batch.core.JobParametersBuilder
import org.springframework.batch.core.StepContribution
import org.springframework.batch.core.configuration.annotation.EnableBatchProcessing
import org.springframework.batch.core.job.builder.JobBuilder
import org.springframework.batch.core.launch.JobLauncher
import org.springframework.batch.core.repository.JobRepository
import org.springframework.batch.core.scope.context.ChunkContext
import org.springframework.batch.core.step.builder.StepBuilder
import org.springframework.batch.core.step.tasklet.Tasklet
import org.springframework.batch.repeat.RepeatStatus
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.autoconfigure.EnableAutoConfiguration
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.EnableAspectJAutoProxy
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseBuilder
import org.springframework.jdbc.datasource.embedded.EmbeddedDatabaseType
import javax.sql.DataSource
import org.springframework.batch.core.Job
import dev.green.jobs.application.batch.GreenJobExecutionListener
import org.springframework.jdbc.support.JdbcTransactionManager
import org.springframework.transaction.PlatformTransactionManager
import java.util.UUID

@SpringBootTest(
    classes = [GreenJobsIntegrationTest.TestConfig::class],
    properties = [
        "green.jobs.api.url=http://localhost:8089/v1/energy-mix",
        "green.jobs.minimum-renewable-percentage=50",
        "green.jobs.gcp-region=europe-west3"
    ]
)
@WireMockTest(httpPort = 8089)
class GreenJobsIntegrationTest {

    @Autowired
    lateinit var testService: TestService

    @Autowired
    lateinit var jobLauncher: JobLauncher

    @Autowired
    lateinit var sampleJob: Job

    @Test
    fun `should allow green job execution when api returns high renewable percentage`() {
        // Mock a green energy mix response (80% renewable)
        stubFor(
            get(urlEqualTo("/v1/energy-mix?region=europe-west3"))
                .willReturn(
                    aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""{"region": "europe-west3", "renewablePercentage": 80}""")
                )
        )

        // Method execution should pass without exception
        assertDoesNotThrow {
            testService.doSomethingGreen()
        }

        // Batch Job execution should complete successfully
        val params = JobParametersBuilder()
            .addString("run.id", UUID.randomUUID().toString())
            .toJobParameters()
            
        val execution = jobLauncher.run(sampleJob, params)
        assertEquals("COMPLETED", execution.status.name)
    }

    @Test
    fun `should deny green job execution when api returns low renewable percentage`() {
        // Mock a non-green energy mix response (20% renewable)
        stubFor(
            get(urlEqualTo("/v1/energy-mix?region=europe-west3"))
                .willReturn(
                    aResponse()
                        .withHeader("Content-Type", "application/json")
                        .withBody("""{"region": "europe-west3", "renewablePercentage": 20}""")
                )
        )

        // Method execution should throw exception because of the GreenJobAspect
        val exception = assertThrows(IllegalStateException::class.java) {
            testService.doSomethingGreen()
        }
        assertTrue(exception.message!!.contains("GreenJob constraints not met"))

        // Batch Job execution should be stopped
        val params = JobParametersBuilder()
            .addString("run.id", UUID.randomUUID().toString())
            .toJobParameters()
            
        val execution = jobLauncher.run(sampleJob, params)
        assertEquals("STOPPED", execution.status.name)
    }

    @Configuration
    @EnableAutoConfiguration
    @EnableAspectJAutoProxy
    @EnableBatchProcessing
    class TestConfig {

        @Bean
        fun dataSource(): DataSource {
            return EmbeddedDatabaseBuilder()
                .setType(EmbeddedDatabaseType.H2)
                .addScript("classpath:org/springframework/batch/core/schema-drop-h2.sql")
                .addScript("classpath:org/springframework/batch/core/schema-h2.sql")
                .build()
        }

        @Bean
        fun transactionManager(dataSource: DataSource): PlatformTransactionManager {
            return JdbcTransactionManager(dataSource)
        }

        @Bean
        fun testService(): TestService {
            return TestService()
        }

        @Bean
        fun sampleJob(
            jobRepository: JobRepository,
            transactionManager: PlatformTransactionManager,
            greenJobExecutionListener: GreenJobExecutionListener
        ): Job {
            val step = StepBuilder("sampleStep", jobRepository)
                .tasklet(object : Tasklet {
                    override fun execute(contribution: StepContribution, chunkContext: ChunkContext): RepeatStatus {
                        println("Executing sample step...")
                        return RepeatStatus.FINISHED
                    }
                }, transactionManager)
                .build()

            return JobBuilder("sampleJob", jobRepository)
                .listener(greenJobExecutionListener)
                .start(step)
                .build()
        }
    }

    open class TestService {
        @GreenJob
        open fun doSomethingGreen() {
            println("Doing something green...")
        }
    }
}
