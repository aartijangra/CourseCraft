package com.eAssess.evaluation_service.Aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class LoggingAspect {

    // Pointcut for Controller methods
    @Pointcut("execution(* com.eAssess.evaluation_service.controller..*(..))")
    public void controllerMethods() {}

    // Pointcut for Service methods
    @Pointcut("execution(* com.eAssess.evaluation_service.service..*(..))")
    public void serviceMethods() {}

    @Before("controllerMethods() || serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        System.out.println("[BEFORE] " + joinPoint.getSignature().toShortString() +
                " | Args: " + Arrays.toString(joinPoint.getArgs()));
    }

    @AfterReturning(pointcut = "controllerMethods() || serviceMethods()", returning = "result")
    public void logAfter(JoinPoint joinPoint, Object result) {
        System.out.println("[AFTER RETURNING] " + joinPoint.getSignature().toShortString() +
                " | Returned: " + result);
    }

    @AfterThrowing(pointcut = "controllerMethods() || serviceMethods()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        System.out.println("[AFTER THROWING] " + joinPoint.getSignature().toShortString() +
                " | Exception: " + ex.getMessage());
    }
}
