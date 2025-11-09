package com.safetyalert.api_gateway.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("alert_service", r -> r.path("/alerts/**", "/sos/**")
                .uri("lb://alert-service"))
            .route("analytics_service", r -> r.path("/analytics/**")
                .uri("lb://analytics-service"))
            .route("user_service", r -> r.path("/users/**", "/profiles/**")
                .uri("lb://user-service"))
            .build();
    }
}