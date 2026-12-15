package org.sid.ebankservice.kafka;

import org.sid.ebankservice.entities.BankAccount;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnMissingBean(AccountEventPublisher.class)
public class NoOpAccountEventPublisher implements AccountEventPublisher {
    @Override
    public void publish(String eventType, BankAccount account) {
        // Kafka désactivé (ebank.kafka.enabled=false)
    }
}
