
package org.example.autolocapi.config;

import java.util.Arrays;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger log =
            LoggerFactory.getLogger(LoggingAspect.class);

    // Avant l'exécution d'une méthode service
    @Before("execution(* org.example.autolocapi.service..*(..))")
    public void logBefore(JoinPoint joinPoint) {

        log.info("========== AOP BEFORE ==========");
        log.info("Classe : {}",
                joinPoint.getTarget().getClass().getSimpleName());
        log.info("Méthode : {}",
                joinPoint.getSignature().getName());
        log.info("Paramètres : {}",
                Arrays.deepToString(joinPoint.getArgs()));
    }

    // Après l'exécution, même en cas d'exception
    @After("execution(* org.example.autolocapi.service..*(..))")
    public void logAfter(JoinPoint joinPoint) {

        log.info("========== AOP AFTER ==========");
        log.info("Fin de la méthode : {}",
                joinPoint.getSignature().getName());
    }

    // Après une exécution réussie
    @AfterReturning(
            pointcut = "execution(* org.example.autolocapi.service..*(..))",
            returning = "result"
    )
    public void logAfterReturning(
            JoinPoint joinPoint, Object result) {

        log.info("========== AOP AFTER RETURNING ==========");
        log.info("Méthode exécutée avec succès : {}",
                joinPoint.getSignature().getName());
        log.info("Type du résultat : {}",
                result == null ? "null" :
                        result.getClass().getSimpleName());
    }
}
