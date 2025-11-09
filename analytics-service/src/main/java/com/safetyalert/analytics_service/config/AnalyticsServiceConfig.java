package com.safetyalert.analytics_service.config;

import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Configuration class for Analytics Service.
 * 
 * Provides configuration for:
 * - MongoDB connection and settings
 * - Security configuration
 * - CORS settings
 * - Async processing
 * - Custom beans
 * 
 * @author MiniMax Agent
 * @version 1.0.0
 */
@Configuration
@EnableWebSecurity
public class AnalyticsServiceConfig extends AbstractMongoClientConfiguration {

    private static final String DATABASE_NAME = "safety_alert_analytics";
    
    /**
     * Configure MongoDB connection settings
     */
    @Override
    protected String getDatabaseName() {
        return DATABASE_NAME;
    }

    /**
     * Create MongoDB client with custom settings
     */
    @Override
    public MongoClient mongoClient() {
        ConnectionString connectionString = new ConnectionString(System.getenv().getOrDefault(
            "MONGODB_URI", "mongodb://localhost:27017/safety_alert_analytics"));
        
        MongoClientSettings mongoClientSettings = MongoClientSettings.builder()
            .applyConnectionString(connectionString)
            .build();
        
        return MongoClients.create(mongoClientSettings);
    }

    /**
     * Configure MongoDB converter with custom settings
     */
    @Override
    public MappingMongoConverter mappingMongoConverter() {
        MappingMongoConverter converter = super.mappingMongoConverter();
        // Configure any custom MongoDB mappings here
        return converter;
    }

    /**
     * Security configuration for the service
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(authz -> authz
                .requestMatchers(
                    "/actuator/health",
                    "/v3/api-docs/**",
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/api/analytics/public/**"
                ).permitAll()
                .anyRequest().authenticated()
            );

        return http.build();
    }

    /**
     * CORS configuration for cross-origin requests
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(Arrays.asList("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Async executor for background processing
     */
    @Bean(name = "analyticsExecutor")
    public Executor analyticsExecutor() {
        return Executors.newFixedThreadPool(10);
    }

    /**
     * Analytics processor executor for heavy data processing
     */
    @Bean(name = "analyticsProcessorExecutor")
    public Executor analyticsProcessorExecutor() {
        return Executors.newFixedThreadPool(5);
    }

    /**
     * Report generation executor
     */
    @Bean(name = "reportExecutor")
    public Executor reportExecutor() {
        return Executors.newFixedThreadPool(3);
    }
}