package dev.green.jobs.application.batch

import dev.green.jobs.domain.model.GcpRegion
import dev.green.jobs.domain.port.`in`.GreenJobCheckerUseCase
import org.slf4j.LoggerFactory
import org.springframework.batch.core.JobExecution
import org.springframework.batch.core.JobExecutionListener

class GreenJobExecutionListener(
    private val greenJobCheckerUseCase: GreenJobCheckerUseCase,
    private val region: GcpRegion,
    private val minRenewablePercentage: Int
) : JobExecutionListener {

    private val log = LoggerFactory.getLogger(javaClass)

    override fun beforeJob(jobExecution: JobExecution) {
        val decision = greenJobCheckerUseCase.checkJobExecution(region, minRenewablePercentage)
        
        if (!decision.isAllowed) {
            log.info("GreenJob check failed for job {}: {}", jobExecution.jobInstance.jobName, decision.reason)
            jobExecution.stop()
            throw IllegalStateException("GreenJob constraints not met: ${decision.reason}")
        } else {
            log.info("GreenJob check passed for job {}: {}", jobExecution.jobInstance.jobName, decision.reason)
        }
    }

    override fun afterJob(jobExecution: JobExecution) {
        // Nothing to do after job
    }
}
