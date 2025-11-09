package com.safetyalert.alert_service.config;


import com.mongodb.ConnectionString;
import com.mongodb.MongoClientSettings;
import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.convert.CustomConversions;
import org.springframework.data.mongodb.config.AbstractMongoClientConfiguration;
import org.springframework.data.mongodb.core.convert.MappingMongoConverter;
import org.springframework.messaging.converter.MappingJackson2MessageConverter;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;

import java.util.List;

@Configuration
@EnableWebSocket
@EnableWebSocketMessageBroker
public class AlertServiceConfig extends AbstractMongoClientConfiguration {

    @Value("${spring.data.mongodb.host:localhost}")
    private String mongoHost;

    @Value("${spring.data.mongodb.port:27017}")
    private int mongoPort;

    @Value("${spring.data.mongodb.database:safety_alerts}")
    private String mongoDatabase;

    @Value("${app.websocket.enabled:true}")
    private boolean websocketEnabled;

    /**
     * Configure MongoDB client with proper connection settings.
     */
    @Override
    protected String getDatabaseName() {
        return mongoDatabase;
    }

    /**
     * Create MongoDB client with connection string configuration.
     */
    @Override
    public MongoClient mongoClient() {
        String connectionString = String.format("mongodb://%s:%d/%s", mongoHost, mongoPort, mongoDatabase);
        ConnectionString connString = new ConnectionString(connectionString);
        MongoClientSettings settings = MongoClientSettings.builder()
                .applyConnectionString(connString)
                .build();
        return MongoClients.create(settings);
    }

    /**
     * Configure WebSocket message broker for real-time alert updates.
     */
    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        if (websocketEnabled) {
            // Enable simple in-memory broker for alert notifications
            config.enableSimpleBroker("/topic", "/queue");
            // Set application destination prefix
            config.setApplicationDestinationPrefixes("/app");
            // Set user destination prefix for private messages
            config.setUserDestinationPrefix("/user");
        }
    }

    /**
     * Load-balanced WebClient for calling other microservices.
     */
    @Bean
    @LoadBalanced
    public WebClient.Builder loadBalancedWebClientBuilder() {
        return WebClient.builder();
    }

    /**
     * Custom message converter for WebSocket messages.
     */
    @Override
    public boolean configureMessageConverters(List<org.springframework.messaging.converter.MessageConverter> converters) {
        // Add Jackson converter for JSON messages
        converters.add(new MappingJackson2MessageConverter());
        return true;
    }

    /**
     * MongoDB converter configuration.
     */
    @Bean
    public MappingMongoConverter mongoConverter(MappingMongoConverter converter) {
        try {
            converter.setCustomConversions(customConversions());
            return converter;
        } catch (Exception e) {
            throw new RuntimeException("Failed to configure MongoDB converter", e);
        }
    }

    /**
     * Custom conversions for MongoDB.
     */
    @Bean
    public CustomConversions customConversions() {
        return CustomConversions.create();
    }
}