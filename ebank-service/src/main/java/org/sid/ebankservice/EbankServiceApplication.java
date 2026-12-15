package org.sid.ebankservice;

import org.sid.ebankservice.entities.BankAccount;
import org.sid.ebankservice.repositories.BankAccountRepository;
import org.sid.ebankservice.services.EbankService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.Bean;

import java.util.Date;
import java.util.UUID;

@SpringBootApplication
@EnableDiscoveryClient
@EnableFeignClients
public class EbankServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(EbankServiceApplication.class, args);
    }

    @Bean
    ToolCallbackProvider bankAccountTools(EbankService ebankService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(ebankService)
                .build();
    }

    @Bean
    CommandLineRunner start(BankAccountRepository bankAccountRepository) {
        return args -> {
            for (long i = 1; i <= 3; i++) {
                for (int j = 1; j <= 5; j++) {
                    String type = Math.random() > 0.5 ? "CURRENT" : "SAVING";
                    double balance = 1000 + Math.random() * 60000;
                    bankAccountRepository.save(BankAccount.builder()
                            .id(UUID.randomUUID().toString())
                            .createdAt(new Date())
                            .balance(balance)
                            .type(type)
                            .customerId(i)
                            .build());
                }
            }
        };
    }
}
