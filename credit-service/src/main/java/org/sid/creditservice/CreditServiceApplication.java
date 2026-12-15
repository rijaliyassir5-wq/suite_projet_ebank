package org.sid.creditservice;

import org.sid.creditservice.entities.Credit;
import org.sid.creditservice.repositories.CreditRepository;
import org.sid.creditservice.services.CreditService;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.Bean;

import java.util.Date;
import java.util.List;

@SpringBootApplication
@EnableDiscoveryClient
public class CreditServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(CreditServiceApplication.class, args);
    }

    @Bean
    ToolCallbackProvider creditTools(CreditService creditService) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(creditService)
                .build();
    }

    @Bean
    CommandLineRunner start(CreditRepository creditRepository) {
        return args -> {
            if (creditRepository.count() > 0) {
                return;
            }
            List<Credit> seeds = List.of(
                    Credit.builder().customerId(1L).amount(15_000).interestRate(3.5).durationMonths(48)
                            .status(CreditService.STATUS_APPROVED).type("PERSONNEL").createdAt(new Date()).build(),
                    Credit.builder().customerId(1L).amount(200_000).interestRate(2.1).durationMonths(240)
                            .status(CreditService.STATUS_ACTIVE).type("IMMOBILIER").createdAt(new Date()).build(),
                    Credit.builder().customerId(2L).amount(25_000).interestRate(4.0).durationMonths(60)
                            .status(CreditService.STATUS_PENDING).type("AUTO").createdAt(new Date()).build(),
                    Credit.builder().customerId(2L).amount(8_000).interestRate(5.2).durationMonths(24)
                            .status(CreditService.STATUS_REJECTED).type("PERSONNEL").createdAt(new Date()).build(),
                    Credit.builder().customerId(3L).amount(12_000).interestRate(3.8).durationMonths(36)
                            .status(CreditService.STATUS_CLOSED).type("AUTO").createdAt(new Date()).build()
            );
            creditRepository.saveAll(seeds);
        };
    }
}