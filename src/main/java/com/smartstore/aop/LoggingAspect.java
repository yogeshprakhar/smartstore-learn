package com.smartstore.aop;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;
import org.springframework.util.StopWatch;

import java.util.Arrays;

/**
  ============================================================
   LOGGING ASPECT — AOP (Aspect-Oriented Programming)
  ============================================================

   AOP lets you inject cross-cutting concerns (logging, timing,
   security, transactions) WITHOUT touching the business logic.

   Core concepts:

   /@Aspect        → marks this class as an Aspect
   /@Component     → makes it a Spring bean

   Pointcut       → WHERE to apply advice (which methods/classes)
   Advice         → WHAT to do (before, after, around the method)
   JoinPoint      → a specific point in execution (method call)
   ProceedingJoinPoint → a JoinPoint that you can proceed() through

   Advice types:
   /@Before         → runs before method execution
   /@After          → runs after (always, even if exception)
   /@AfterReturning → runs after successful return
   /@AfterThrowing  → runs when method throws exception
   /@Around         → wraps the method (most powerful, controls execution)
 */
@Aspect
@Component
@Slf4j
public class LoggingAspect {

    /**
     * Pointcut: all public methods in any service class.
     * Expression breakdown:
     *   execution(* ...)  → any return type
     *   com.smartstore.service.*  → in service package
     *   .*(...)            → any method, any args
     */
    @Pointcut("execution(* com.smartstore.service.*.*(..))")
    private void serviceLayerPointcut() {}

    /**
     * Pointcut: all methods in controller package
     */
    @Pointcut("execution(* com.smartstore.controller.*.*(..))")
    private void controllerLayerPointcut() {}

    /**
     * /@Around advice — most powerful.
     * Controls method execution: can modify args, return value, or suppress exceptions.
     *
     * Here: measures execution time and logs entry/exit.
     */
    @Around("serviceLayerPointcut()")
    public Object logExecutionTime(ProceedingJoinPoint joinPoint) throws Throwable {
        String className  = joinPoint.getSignature().getDeclaringType().getSimpleName();
        String methodName = joinPoint.getSignature().getName();

        log.debug("→ {}.{}() called with args: {}",
                className, methodName, Arrays.toString(joinPoint.getArgs()));

        StopWatch stopWatch = new StopWatch();
        stopWatch.start();

        Object result;
        try {
            result = joinPoint.proceed(); // ← executes the actual method
        } catch (Exception ex) {
            log.error("✗ {}.{}() threw exception: {}", className, methodName, ex.getMessage());
            throw ex; // re-throw — don't swallow
        } finally {
            stopWatch.stop();
        }

        log.debug("← {}.{}() returned in {}ms", className, methodName, stopWatch.getTotalTimeMillis());
        return result;
    }

    /**
     * /@Before advice — logs every controller method entry.
     */
    @Before("controllerLayerPointcut()")
    public void logControllerEntry(JoinPoint joinPoint) {
        log.info("➤ API call: {}.{}()",
                joinPoint.getSignature().getDeclaringType().getSimpleName(),
                joinPoint.getSignature().getName());
    }

    /**
     * /@AfterThrowing — fires ONLY when an exception escapes the service layer.
     * Great for centralized error monitoring / alerting.
     */
    @AfterThrowing(pointcut = "serviceLayerPointcut()", throwing = "exception")
    public void logServiceException(JoinPoint joinPoint, Throwable exception) {
        log.error("💥 Exception in {}.{}(): {}",
                joinPoint.getSignature().getDeclaringType().getSimpleName(),
                joinPoint.getSignature().getName(),
                exception.getMessage());
    }
}
