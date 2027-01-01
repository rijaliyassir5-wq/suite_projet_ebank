package org.sid.ebankservice.kafka;

import org.sid.ebankservice.entities.BankAccount;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "ebank.kafka.enabled", havingValue = "false", matchIfMissing = true)
public class NoOpAccountEventPublisher implements AccountEventPublisher {
    @Override
    public void publish(String eventType, BankAccount account) {
        // Kafka désactivé (ebank.kafka.enabled=false)
    }
}
