
package org.example.autolocapi.config;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PerformanceAspect {

    private static final Logger log =
            LoggerFactory.getLogger(PerformanceAspect.class);

    @Around("execution(* org.example.autolocapi.service..*(..))")
    public Object measureExecutionTime(
            ProceedingJoinPoint joinPoint) throws Throwable {

        long start = System.nanoTime();

        try {
            return joinPoint.proceed();
        } finally {
            long end = System.nanoTime();

            double duration =
                    (end - start) / 1_000_000.0;

            log.info("========== AOP AROUND ==========");
            log.info("Méthode : {}",
                    joinPoint.getSignature().getName());
            log.info("Temps d'exécution : {} ms", duration);
        }
    }
}
