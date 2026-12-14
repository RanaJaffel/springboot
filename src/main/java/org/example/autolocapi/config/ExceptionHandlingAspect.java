
package org.example.autolocapi.config;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class ExceptionHandlingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(ExceptionHandlingAspect.class);

    @AfterThrowing(
            pointcut = "execution(* org.example.autolocapi.service..*(..))",
            throwing = "exception"
    )
    public void logException(
            JoinPoint joinPoint, Throwable exception) {

        log.error("========== AOP AFTER THROWING ==========");
        log.error("Méthode : {}",
                joinPoint.getSignature().getName());
        log.error("Exception : {}",
                exception.getMessage());
    }
}
