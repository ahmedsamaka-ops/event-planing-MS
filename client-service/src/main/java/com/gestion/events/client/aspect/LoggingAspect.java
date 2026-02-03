package com.gestion.events.client.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Arrays;

/**
 * Aspect pour la journalisation automatique des méthodes de service
 * Implémente la journalisation transversale avec Spring AOP
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Pointcut pour toutes les méthodes des classes Service
     */
    @Pointcut("execution(* com.gestion.events.client.service..*.*(..))")
    public void serviceLayerMethods() {}

    /**
     * Pointcut pour toutes les méthodes des Controllers
     */
    @Pointcut("execution(* com.gestion.events.client.controller..*.*(..))")
    public void controllerLayerMethods() {}

    /**
     * Pointcut pour toutes les méthodes du Repository
     */
    @Pointcut("execution(* com.gestion.events.client.repository..*.*(..))")
    public void repositoryLayerMethods() {}

    /**
     * Pointcut combiné pour Service et Controller
     */
    @Pointcut("serviceLayerMethods() || controllerLayerMethods()")
    public void applicationLayerMethods() {}

    /**
     * Log avant l'exécution d'une méthode
     */
    @Before("serviceLayerMethods()")
    public void logMethodEntry(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();

        log.info("➡️  ENTRÉE: {}.{}() avec arguments: {}", 
                className, methodName, formatArguments(args));
    }

    /**
     * Log après l'exécution réussie d'une méthode
     */
    @AfterReturning(pointcut = "serviceLayerMethods()", returning = "result")
    public void logMethodExit(JoinPoint joinPoint, Object result) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.info("✅ SORTIE: {}.{}() - Résultat: {}", 
                className, methodName, formatResult(result));
    }

    /**
     * Log après une exception
     */
    @AfterThrowing(pointcut = "serviceLayerMethods()", throwing = "exception")
    public void logMethodException(JoinPoint joinPoint, Throwable exception) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.error("❌ EXCEPTION dans {}.{}(): {} - {}", 
                className, methodName, 
                exception.getClass().getSimpleName(), 
                exception.getMessage());
        
        // Log de la stack trace pour les exceptions critiques
        if (isErrorLevel(exception)) {
            log.error("Stack trace complète:", exception);
        }
    }

    /**
     * Mesure le temps d'exécution des méthodes de service
     */
    @Around("serviceLayerMethods()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        String className = methodSignature.getDeclaringType().getSimpleName();
        String methodName = methodSignature.getName();

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        Object result;
        try {
            result = joinPoint.proceed();
        } finally {
            stopWatch.stop();
            long executionTime = stopWatch.getTotalTimeMillis();

            // Log avec différents niveaux selon le temps d'exécution
            if (executionTime > 1000) {
                log.warn("⏱️  PERFORMANCE: {}.{}() - Temps d'exécution: {}ms (LENT)", 
                        className, methodName, executionTime);
            } else if (executionTime > 500) {
                log.info("⏱️  PERFORMANCE: {}.{}() - Temps d'exécution: {}ms (MOYEN)", 
                        className, methodName, executionTime);
            } else {
                log.debug("⏱️  PERFORMANCE: {}.{}() - Temps d'exécution: {}ms", 
                        className, methodName, executionTime);
            }
        }

        return result;
    }

    /**
     * Log pour les appels au repository (niveau DEBUG)
     */
    @Around("repositoryLayerMethods()")
    public Object logRepositoryCall(ProceedingJoinPoint joinPoint) throws Throwable {
        String methodName = joinPoint.getSignature().getName();
        
        StopWatch stopWatch = new StopWatch();
        stopWatch.start();
        
        Object result = joinPoint.proceed();
        
        stopWatch.stop();
        log.debug("🗄️  REPOSITORY: {}() - {}ms", methodName, stopWatch.getTotalTimeMillis());
        
        return result;
    }

    /**
     * Formate les arguments pour le logging
     */
    private String formatArguments(Object[] args) {
        if (args == null || args.length == 0) {
            return "[]";
        }

        return Arrays.stream(args)
                .map(arg -> {
                    if (arg == null) {
                        return "null";
                    }
                    String value = arg.toString();
                    // Masquer les données sensibles
                    if (containsSensitiveData(value)) {
                        return "[MASQUÉ]";
                    }
                    // Tronquer les valeurs longues
                    if (value.length() > 100) {
                        return value.substring(0, 100) + "...";
                    }
                    return value;
                })
                .toList()
                .toString();
    }

    /**
     * Formate le résultat pour le logging
     */
    private String formatResult(Object result) {
        if (result == null) {
            return "null";
        }

        String value = result.toString();
        // Tronquer les résultats longs
        if (value.length() > 200) {
            return value.substring(0, 200) + "... [tronqué]";
        }
        return value;
    }

    /**
     * Vérifie si la valeur contient des données sensibles
     */
    private boolean containsSensitiveData(String value) {
        String lowerValue = value.toLowerCase();
        return lowerValue.contains("password") || 
               lowerValue.contains("token") || 
               lowerValue.contains("secret") ||
               lowerValue.contains("credential");
    }

    /**
     * Détermine si l'exception nécessite un log de niveau ERROR
     */
    private boolean isErrorLevel(Throwable exception) {
        // Les exceptions métier connues sont loguées en WARN
        String exceptionName = exception.getClass().getSimpleName();
        return !exceptionName.contains("NotFoundException") &&
               !exceptionName.contains("AlreadyExistsException") &&
               !exceptionName.contains("ValidationException");
    }
}
