package com.eAssess.api_gateway.Aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;

import java.util.Arrays;
import java.util.List;

@Aspect
@Component
public class GatewaySecurityAspect {

    private static final Logger logger = LoggerFactory.getLogger(GatewaySecurityAspect.class);

    private static final List<String> SENSITIVE_HEADERS = Arrays.asList(
            "authorization", "x-auth-user", "x-auth-roles", "cookie"
    );

    @Pointcut("execution(* com.eAssess.api_gateway.filter.AuthenticationFilter.apply(..))")
    public void authenticationFilter() {}

    @Pointcut("execution(* com.eAssess.api_gateway.filter.RoleBasedAuthorizationFilter.apply(..))")
    public void authorizationFilter() {}

    @Before("authenticationFilter()")
    public void logAuthenticationAttempt(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length > 0 && args[0] instanceof ServerWebExchange) {
            ServerWebExchange exchange = (ServerWebExchange) args[0];
            ServerHttpRequest request = exchange.getRequest();

            String clientIp = getClientIp(request);
            String userAgent = request.getHeaders().getFirst("User-Agent");
            String path = request.getURI().getPath();
            String method = request.getMethod().toString();

            logger.info("Authentication attempt - IP: {}, Path: {} {}, User-Agent: {}",
                    clientIp, method, path, userAgent);
        }
    }

    @AfterReturning("authenticationFilter()")
    public void logSuccessfulAuthentication(JoinPoint joinPoint) {
        logger.info("Authentication successful");
    }

    @Before("authorizationFilter()")
    public void logAuthorizationAttempt(JoinPoint joinPoint) {
        Object[] args = joinPoint.getArgs();
        if (args.length > 0 && args[0] instanceof ServerWebExchange) {
            ServerWebExchange exchange = (ServerWebExchange) args[0];
            ServerHttpRequest request = exchange.getRequest();

            String roles = request.getHeaders().getFirst("X-Auth-Roles");
            String path = request.getURI().getPath();

            logger.info("Authorization attempt - Path: {}, User Roles: {}", path, roles);
        }
    }

    @Around("execution(* com.eAssess.api_gateway.filter.*.onError(..))")
    public Object logSecurityErrors(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        if (args.length >= 2) {
            String message = (String) args[1];
            logger.warn("Security error occurred: {}", message);
        }
        return joinPoint.proceed();
    }

    private String getClientIp(ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }

        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }

        return request.getRemoteAddress() != null ?
                request.getRemoteAddress().getAddress().getHostAddress() : "unknown";
    }
}