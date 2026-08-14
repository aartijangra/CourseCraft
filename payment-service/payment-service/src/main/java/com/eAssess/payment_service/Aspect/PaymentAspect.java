package com.eAssess.payment_service.Aspect;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class PaymentAspect {

    @Pointcut("execution(* com.eAssess.payment_service.controller.PaymentController.*(..)) || execution(* com.eAssess.payment_service.service.StripeService.*(..))")
    public void paymentMethods() {}

    @Around("paymentMethods()")
    public Object logExecutionDetails(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
        String className = methodSignature.getDeclaringType().getSimpleName();
        String methodName = methodSignature.getName();

        long start = System.currentTimeMillis();
        System.out.println("➡ Entering method: " + className + "." + methodName);

        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Exception e) {
            System.out.println("Exception in method: " + className + "." + methodName + " | " + e.getMessage());
            throw e;
        }

        long end = System.currentTimeMillis();
        System.out.println("Exiting method: " + className + "." + methodName + " | Execution time: " + (end - start) + "ms");

        return result;
    }
}