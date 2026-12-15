package org.sid.analyticsservice;

import org.sid.analyticsservice.services.AnalyticsService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

@SpringBootApplication
@EnableDiscoveryClient
public class AnalyticsServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(AnalyticsServiceApplication.class, args);
    }

    @Bean
    ToolCallbackProvider analyticsTools(AnalyticsService analyticsService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(analyticsService)
                .build();
    }
}