package com.eAssess.api_gateway.Aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class FilterLoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(FilterLoggingAspect.class);

    @Pointcut("execution(* com.eAssess.api_gateway.filter.*.apply(..))")
    public void filterApplyMethods() {}

    @Pointcut("execution(* com.eAssess.api_gateway.filter.*.*(..))")
    public void allFilterMethods() {}

    @Around("filterApplyMethods()")
    public Object logFilterExecution(ProceedingJoinPoint joinPoint) throws Throwable {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        long startTime = System.currentTimeMillis();

        logger.info("=== {} Filter Started ===", className);

        try {
            Object result = joinPoint.proceed();
            long executionTime = System.currentTimeMillis() - startTime;
            logger.info("=== {} Filter Completed in {}ms ===", className, executionTime);
            return result;
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("=== {} Filter Failed after {}ms: {} ===",
                    className, executionTime, e.getMessage());
            throw e;
        }
    }

    @Before("execution(* com.eAssess.api_gateway.filter.AuthenticationFilter.isTokenValid(..))")
    public void logTokenValidation(JoinPoint joinPoint) {
        logger.debug("Validating JWT token");
    }

    @AfterReturning(pointcut = "execution(* com.eAssess.api_gateway.filter.AuthenticationFilter.extractUsername(..))",
            returning = "username")
    public void logUserExtraction(String username) {
        logger.info("Extracted username: {}", username);
    }

    @AfterReturning(pointcut = "execution(* com.eAssess.api_gateway.filter.RoleBasedAuthorizationFilter.apply(..))",
            returning = "result")
    public void logAuthorizationSuccess(Object result) {
        logger.info("Authorization check passed");
    }

    @AfterThrowing(pointcut = "allFilterMethods()", throwing = "ex")
    public void logFilterException(JoinPoint joinPoint, Exception ex) {
        String methodName = joinPoint.getSignature().getName();
        String className = joinPoint.getTarget().getClass().getSimpleName();
        logger.error("Exception in {}.{}: {}", className, methodName, ex.getMessage(), ex);
    }
}