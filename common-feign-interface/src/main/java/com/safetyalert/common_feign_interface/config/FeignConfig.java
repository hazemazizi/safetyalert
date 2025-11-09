package com.safetyalert.common_feign_interface.config;

import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableFeignClients(basePackages = "com.safetyalert.common.feign")
public class FeignConfig {

    // Configuration for Feign clients
    // This enables automatic discovery of Feign client interfaces
    // and configures them to use service discovery for load balancing
}