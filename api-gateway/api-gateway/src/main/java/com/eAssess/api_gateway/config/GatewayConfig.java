package com.eAssess.api_gateway.config;

import com.eAssess.api_gateway.filter.AuthenticationFilter;
import com.eAssess.api_gateway.filter.RoleBasedAuthorizationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

@Configuration
public class GatewayConfig {

    @Autowired
    private AuthenticationFilter authFilter;

    @Autowired
    private RoleBasedAuthorizationFilter roleFilter;

    @Bean
    public RouteLocator routes(RouteLocatorBuilder builder) {
        return builder.routes()
                // Auth service routes
                .route("auth-service", r -> r
                        .path("/auth/**", "/register", "/login","user/{userId}")
                        .uri("lb://AUTH-SERVICE"))

                // Admin-only routes
                .route("auth-service", r -> r
                        .path("/admin/**")
                        .filters(f -> f
                                .filter(authFilter.apply(new AuthenticationFilter.Config()))
                                .filter(getRoleFilterForAdmin()))
                        .uri("lb://AUTH-SERVICE"))

                // Problem service routes
                .route("problem-service", r -> r
                        .path("/problem/**")
                        .filters(f -> f
                                .filter(authFilter.apply(new AuthenticationFilter.Config()))
                                .filter(getRoleFilterForAdmin()))
                        .uri("lb://PROBLEM-SERVICE"))

                // Evaluation service routes
                .route("evaluation-service", r -> r
                        .path("/exam/**")
                        .filters(f -> f
                                .filter(authFilter.apply(new AuthenticationFilter.Config()))
                                .filter(getRoleFilterForAnyUser()))
                        .uri("lb://EVALUATION-SERVICE"))

                // payment service routes - protected product paths
                .route("payment-service-protected", r -> r
                        .path("/payment/**")
                        .and()
                        .not(p -> p.path("/payment/cancel", "/payment/success"))
                        .filters(f -> f
                                .filter(authFilter.apply(new AuthenticationFilter.Config()))
                                .filter(getRoleFilterForAnyUser()))
                        .uri("lb://PAYMENT-SERVICE"))

                // payment service routes - unprotected product paths
                .route("payment-service-unprotected", r -> r
                        .path("/payment/cancel", "/payment/success")
                        .uri("lb://PAYMENT-SERVICE"))

                // certificate service routes - protected product paths
                .route("certificate-service-protected", r -> r
                        .path("/api/certificate/**")
                        .and()
                        .not(p -> p.path("/api/certificate/generate", "/api/certificate/{examId}/{userId}","/api/certificate/download/{fileName:.+}"))
                        .filters(f -> f
                                .filter(authFilter.apply(new AuthenticationFilter.Config()))
                                .filter(getRoleFilterForAnyUser()))
                        .uri("lb://CERTIFICATE-SERVICE"))

                // certificate service routes - unprotected product paths
                .route("certificate-service-unprotected", r -> r
                        .path("/api/certificate/generate", "/api/certificate/{examId}/{userId}","/api/certificate/download/{fileName:.+}")
                        .uri("lb://CERTIFICATE-SERVICE"))

                .build();
    }

    private GatewayFilter getRoleFilterForAdmin() {
        RoleBasedAuthorizationFilter.Config config = new RoleBasedAuthorizationFilter.Config();
        config.setRequiredRoles(Arrays.asList("ROLE_ADMIN"));
        return roleFilter.apply(config);
    }

    private GatewayFilter getRoleFilterForAnyUser() {
        RoleBasedAuthorizationFilter.Config config = new RoleBasedAuthorizationFilter.Config();
        config.setRequiredRoles(Arrays.asList("ROLE_USER", "ROLE_ADMIN"));
        return roleFilter.apply(config);
    }
}