package org.sid.bankaccountservice;

import org.sid.bankaccountservice.entities.Compte;
import org.sid.bankaccountservice.enums.TypeCompte;
import org.sid.bankaccountservice.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.Date;
import java.util.UUID;
import java.util.stream.Stream;

@SpringBootApplication
public class BankAccountServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(BankAccountServiceApplication.class, args);
    }

    @Bean
    CommandLineRunner start(CompteRepository compteRepository) {
        return args -> {
            Stream.of("MAD", "USD", "EUR").forEach(currency -> {
                Compte compte = Compte.builder()
                        .id(UUID.randomUUID().toString())
                        .createdAt(new Date())
                        .balance(10000 + Math.random() * 90000)
                        .currency(currency)
                        .type(Math.random() > 0.5 ? TypeCompte.COURANT : TypeCompte.EPARGNE)
                        .build();
                compteRepository.save(compte);
            });
            compteRepository.findAll().forEach(c ->
                    System.out.println(c.getId() + " | " + c.getType() + " | " + c.getBalance()));
        };
    }
}
