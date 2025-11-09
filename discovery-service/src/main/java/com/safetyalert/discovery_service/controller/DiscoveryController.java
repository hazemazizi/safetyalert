package com.safetyalert.discovery_service.controller;

import com.netflix.appinfo.InstanceInfo;
import com.netflix.discovery.EurekaClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/discovery")
public class DiscoveryController {

    @Autowired
    private EurekaClient eurekaClient;

    @GetMapping("/services")
    public Map<String, Object> getRegisteredServices() {
        Map<String, Object> response = new HashMap<>();
        
        List<String> applications = eurekaClient.getApplications()
            .getRegisteredApplications()
            .stream()
            .map(app -> app.getName())
            .collect(Collectors.toList());
        
        response.put("totalServices", applications.size());
        response.put("services", applications);
        response.put("timestamp", System.currentTimeMillis());
        
        return response;
    }

    @GetMapping("/health")
    public Map<String, Object> getServiceHealth() {
        Map<String, Object> response = new HashMap<>();
        
        try {
            List<String> services = eurekaClient.getApplications()
                .getRegisteredApplications()
                .stream()
                .map(app -> {
                    Map<String, Object> serviceInfo = new HashMap<>();
                    serviceInfo.put("name", app.getName());
                    serviceInfo.put("instanceCount", app.size());
                    
                    long upInstances = app.getInstances()
                        .stream()
                        .filter(instance -> instance.getStatus() == InstanceInfo.InstanceStatus.UP)
                        .count();
                    
                    serviceInfo.put("upInstances", upInstances);
                    serviceInfo.put("downInstances", app.size() - upInstances);
                    
                    return serviceInfo;
                })
                .collect(Collectors.toList());
            
            response.put("status", "UP");
            response.put("services", services);
            response.put("totalInstances", services.stream()
                .mapToInt(s -> (Integer) s.get("instanceCount")).sum());
        } catch (Exception e) {
            response.put("status", "DOWN");
            response.put("error", e.getMessage());
        }
        
        return response;
    }

    @GetMapping("/eureka/apps")
    public List<Map<String, Object>> getApplications() {
        return eurekaClient.getApplications()
            .getRegisteredApplications()
            .stream()
            .map(app -> {
                Map<String, Object> appInfo = new HashMap<>();
                appInfo.put("name", app.getName());
                appInfo.put("instances", app.getInstances().stream()
                    .map(instance -> {
                        Map<String, Object> instanceInfo = new HashMap<>();
                        instanceInfo.put("instanceId", instance.getInstanceId());
                        instanceInfo.put("hostName", instance.getHostName());
                        instanceInfo.put("app", instance.getAppName());
                        instanceInfo.put("ipAddr", instance.getIPAddr());
                        instanceInfo.put("status", instance.getStatus().name());
                        instanceInfo.put("overriddenStatus", instance.getOverriddenStatus().name());
                        instanceInfo.put("port", instance.getPort());
                        instanceInfo.put("securePort", instance.getSecurePort());
                        instanceInfo.put("dataCenterInfo", instance.getDataCenterInfo().getName());
                        return instanceInfo;
                    })
                    .collect(Collectors.toList()));
                return appInfo;
            })
            .collect(Collectors.toList());
    }
}