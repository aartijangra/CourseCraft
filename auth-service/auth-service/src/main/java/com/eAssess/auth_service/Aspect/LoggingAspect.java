package com.eAssess.auth_service.Aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.eAssess.auth_service.Service.UserService.*(..))")
    public void logBeforeServiceMethods(JoinPoint joinPoint) {
        logger.info("[Before] UserService - Method: {}", joinPoint.getSignature().getName());
    }

    @AfterReturning(pointcut = "execution(* com.eAssess.auth_service.Service.UserService.*(..))", returning = "result")
    public void logAfterReturningServiceMethods(JoinPoint joinPoint, Object result) {
        logger.info("[AfterReturning] UserService - Method: {}, Result: {}", joinPoint.getSignature().getName(), result);
    }

    @Before("execution(* com.eAssess.auth_service.Controller.UserController.*(..))")
    public void logBeforeControllerMethods(JoinPoint joinPoint) {
        logger.info("[Before] UserController - Method: {}", joinPoint.getSignature().getName());
    }
}
