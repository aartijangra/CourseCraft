package com.eAssess.certificate_service.Aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import java.util.Arrays;

@Aspect
@Component
public class CertificateServiceAspect {

    private static final Logger logger = LoggerFactory.getLogger(CertificateServiceAspect.class);

    @Pointcut("execution(public * com.eAssess.certificate_service.service.CertificateService.*(..))")
    public void serviceMethods() {}

    @Before("serviceMethods()")
    public void logBefore(JoinPoint joinPoint) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        logger.info("STARTED: {} with arguments {}", methodSignature.getMethod().getName(), Arrays.toString(joinPoint.getArgs()));
    }

    @AfterReturning(value = "serviceMethods()", returning = "result")
    public void logAfterReturning(JoinPoint joinPoint, Object result) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        logger.info("COMPLETED: {} returned {}", methodSignature.getMethod().getName(), result);
    }

    @AfterThrowing(value = "serviceMethods()", throwing = "ex")
    public void logAfterThrowing(JoinPoint joinPoint, Throwable ex) {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        logger.error("EXCEPTION in {}: {}", methodSignature.getMethod().getName(), ex.getMessage(), ex);
    }
}