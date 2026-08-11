package com.learning.employeemanagement.config;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

/**
 * Aspect-Oriented Programming demo.
 *
 * @Aspect    → marks this as an AOP aspect.
 * @Component → register as a Spring bean.
 * @Pointcut  → reusable expression matching join points.
 * @Around    → wraps the matched methods (before + after).
 *
 * This aspect logs the entry/exit and duration of every service method.
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Pointcut("execution(* com.learning.employeemanagement.service..*(..))")
    public void serviceMethods() {}

    @Around("serviceMethods()")
    public Object logAround(ProceedingJoinPoint pjp) throws Throwable {
        String sig = pjp.getSignature().toShortString();
        long start = System.currentTimeMillis();
        log.debug("➡️  enter  {}", sig);
        try {
            Object result = pjp.proceed();
            log.debug("⬅️  exit   {} ({} ms)", sig, System.currentTimeMillis() - start);
            return result;
        } catch (Throwable t) {
            log.warn("❌ throws {} → {}", sig, t.getMessage());
            throw t;
        }
    }
}
