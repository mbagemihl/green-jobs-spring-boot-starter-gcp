package dev.green.jobs.application.aop

import dev.green.jobs.domain.model.GcpRegion
import dev.green.jobs.domain.port.`in`.GreenJobCheckerUseCase
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect
import org.slf4j.LoggerFactory

@Aspect
class GreenJobAspect(
    private val greenJobCheckerUseCase: GreenJobCheckerUseCase,
    private val region: GcpRegion,
    private val minRenewablePercentage: Int
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Around("@annotation(dev.green.jobs.application.annotation.GreenJob)")
    fun checkGreenJob(joinPoint: ProceedingJoinPoint): Any? {
        val methodName = joinPoint.signature.name
        val decision = greenJobCheckerUseCase.checkJobExecution(region, minRenewablePercentage)

        if (!decision.isAllowed) {
            log.info("GreenJob check failed for method {}: {}", methodName, decision.reason)
            // By returning null or throwing an exception we prevent execution.
            // Throwing an exception is usually safer so the caller knows it didn't run.
            throw IllegalStateException("GreenJob constraints not met for $methodName: ${decision.reason}")
        }

        log.info("GreenJob check passed for method {}: {}", methodName, decision.reason)
        return joinPoint.proceed()
    }
}
