package org.sid.ebankservice.kafka;

import org.sid.ebankservice.entities.BankAccount;

public interface AccountEventPublisher {
    void publish(String eventType, BankAccount account);
}
