package com.gestion.events.auth.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Aspect logging pour tracer l'exécution des méthodes de service
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Pointcut pour toutes les méthodes dans le package service
     */
    @Pointcut("execution(* com.gestion.events.auth.service..*(..))")
    public void serviceMethods() {
    }

    /**
     * Advice Around pour logger entrée, sortie et temps d'exécution
     */
    @Around("serviceMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        long start = System.currentTimeMillis();
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        Object[] args = joinPoint.getArgs();

        log.info("Entrée dans la méthode: {}.{} avec les arguments : {}", className, methodName, Arrays.toString(args));

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable e) {
            log.error("Exception dans {}.{} : {} - {}", className, methodName, e.getClass().getName(), e.getMessage());
            throw e;
        }

        long executionTime = System.currentTimeMillis() - start;
        log.info("Sortie de la méthode: {}.{} - Temps d'exécution : {} ms - Résultat : {}",
                className, methodName, executionTime, result);

        return result;
    }

    /**
     * Advice AfterThrowing pour logger les exceptions avec stack trace
     */
    @AfterThrowing(pointcut = "serviceMethods()", throwing = "e")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable e) {
        log.error("Exception levée dans {}.{}() avec cause = {}",
                joinPoint.getSignature().getDeclaringTypeName(),
                joinPoint.getSignature().getName(),
                e.getCause() != null ? e.getCause() : "NULL");

        log.error("Stack trace complète :", e);
    }
}
