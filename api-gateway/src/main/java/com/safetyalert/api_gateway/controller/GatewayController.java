package com.safetyalert.api_gateway.controller;


import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/gateway")
public class GatewayController {

    private final RouteDefinitionLocator routeDefinitionLocator;

    public GatewayController(RouteDefinitionLocator routeDefinitionLocator) {
        this.routeDefinitionLocator = routeDefinitionLocator;
    }

    @GetMapping("/routes")
    public Mono<Map<String, Object>> getRoutes() {
        return routeDefinitionLocator.getRouteDefinitions()
            .collectList()
            .map(routeDefinitions -> {
                Map<String, Object> response = new HashMap<>();
                List<Map<String, Object>> routes = routeDefinitions.stream()
                    .map(this::convertRouteDefinition)
                    .collect(Collectors.toList());
                
                response.put("routes", routes);
                response.put("total", routes.size());
                response.put("timestamp", System.currentTimeMillis());
                
                return response;
            });
    }

    @GetMapping("/health")
    public Mono<Map<String, Object>> getHealth() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("gateway", "api-gateway");
        health.put("port", 8080);
        health.put("timestamp", System.currentTimeMillis());
        return Mono.just(health);
    }

    @GetMapping("/info")
    public Mono<Map<String, Object>> getInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", "api-gateway");
        info.put("description", "Spring Cloud Gateway for Safety Alert System");
        info.put("version", "1.0.0");
        info.put("endpoints", Map.of(
            "alerts", "/alerts/** -> alert-service",
            "analytics", "/analytics/** -> analytics-service", 
            "users", "/users/** -> user-service"
        ));
        return Mono.just(info);
    }

    private Map<String, Object> convertRouteDefinition(RouteDefinition routeDefinition) {
        Map<String, Object> route = new HashMap<>();
        route.put("id", routeDefinition.getId());
        route.put("uri", routeDefinition.getUri().toString());
        route.put("order", routeDefinition.getOrder());
        route.put("predicates", routeDefinition.getPredicates());
        route.put("filters", routeDefinition.getFilters());
        return route;
    }
}