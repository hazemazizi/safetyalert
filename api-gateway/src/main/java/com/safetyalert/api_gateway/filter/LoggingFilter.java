package com.safetyalert.api_gateway.filter;


import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Component
public class LoggingFilter implements GlobalFilter, Ordered {

    private static final org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(LoggingFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        
        // Add correlation ID for request tracing
        String correlationId = UUID.randomUUID().toString();
        exchange.getResponse().getHeaders().add("X-Correlation-Id", correlationId);
        
        // Add request start time
        long startTime = System.currentTimeMillis();
        exchange.getResponse().getHeaders().add("X-Request-Start", String.valueOf(startTime));
        
        // Log request
        logRequest(exchange, correlationId);
        
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            long duration = System.currentTimeMillis() - startTime;
            logResponse(exchange, duration, correlationId);
        }));
    }

    private void logRequest(ServerWebExchange exchange, String correlationId) {
        ServerHttpRequest request = exchange.getRequest();
        String method = request.getMethod().name();
        String path = request.getURI().getPath();
        String query = request.getURI().getQuery();
        String userAgent = request.getHeaders().getFirst("User-Agent");
        String clientIp = getClientIpAddress(request);
        
        logger.info("REQUEST [{}] {} {} - IP: {}, User-Agent: {}", 
            correlationId, method, path + (query != null ? "?" + query : ""), clientIp, userAgent);
    }

    private void logResponse(ServerWebExchange exchange, long duration, String correlationId) {
        String path = exchange.getRequest().getURI().getPath();
        int statusCode = exchange.getResponse().getStatusCode() != null ? 
            exchange.getResponse().getStatusCode().value() : 0;
        
        logger.info("RESPONSE [{}] {} - Status: {}, Duration: {}ms", 
            correlationId, path, statusCode, duration);
    }

    private String getClientIpAddress(ServerHttpRequest request) {
        String xForwardedFor = request.getHeaders().getFirst("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        
        String xRealIp = request.getHeaders().getFirst("X-Real-IP");
        if (xRealIp != null && !xRealIp.isEmpty()) {
            return xRealIp;
        }
        
        return request.getRemoteAddress() != null ? 
            request.getRemoteAddress().getHostString() : "unknown";
    }

    @Override
    public int getOrder() {
        return -1; // Execute this filter as early as possible
    }
}