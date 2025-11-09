package com.safetyalert.api_gateway.filter;


import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Component
@Order(-10)
public class ErrorHandlerFilter implements GlobalFilter {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        return chain.filter(exchange)
            .onErrorResume(throwable -> {
                ServerHttpResponse response = exchange.getResponse();
                
                // Set error status based on exception type
                if (throwable instanceof org.springframework.cloud.gateway.support.NotFoundException) {
                    response.setStatusCode(HttpStatus.SERVICE_UNAVAILABLE);
                } else if (throwable instanceof org.springframework.web.reactive.function.client.WebClientRequestException) {
                    response.setStatusCode(HttpStatus.GATEWAY_TIMEOUT);
                } else {
                    response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR);
                }
                
                // Add error headers
                response.getHeaders().add("X-Error", throwable.getClass().getSimpleName());
                response.getHeaders().add("X-Error-Message", throwable.getMessage());
                
                // Log the error
                org.slf4j.Logger logger = org.slf4j.LoggerFactory.getLogger(ErrorHandlerFilter.class);
                logger.error("Gateway error for request {}: {}", 
                    exchange.getRequest().getURI(), throwable.getMessage(), throwable);
                
                // Return a simple error response
                String errorBody = "{\"error\": \"Service temporarily unavailable\", \"timestamp\": " + 
                    System.currentTimeMillis() + "}";
                
                return response.writeWith(
                    Mono.just(
                        response.bufferFactory().wrap(errorBody.getBytes())
                    )
                );
            });
    }
}