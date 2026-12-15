package org.sid.customerservice;

import org.sid.customerservice.entities.Customer;
import org.sid.customerservice.services.CustomerService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.List;

@SpringBootApplication
@EnableDiscoveryClient
public class CustomerServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CustomerServiceApplication.class, args);
    }

    @Bean
    ToolCallbackProvider customerTools(CustomerService customerService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(customerService)
                .build();
    }

    @Bean
    CommandLineRunner start(CustomerService customerService) {
        return args -> {
            List.of("Mohammed", "Iman", "Yassin").forEach(name ->
                    customerService.saveCustomer(Customer.builder()
                            .name(name)
                            .email(name.toLowerCase() + "@gmail.com")
                            .build())
            );
        };
    }
}
