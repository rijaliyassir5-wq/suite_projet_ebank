package org.sid.ebankservice.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.sid.ebankservice.entities.BankAccount;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ConditionalOnProperty(name = "ebank.kafka.enabled", havingValue = "true")
public class KafkaAccountEventPublisher implements AccountEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(KafkaAccountEventPublisher.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public KafkaAccountEventPublisher(
            KafkaTemplate<String, String> kafkaTemplate,
            ObjectMapper objectMapper,
            @Value("${ebank.kafka.topic:bank-account-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    @Override
    public void publish(String eventType, BankAccount account) {
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("eventType", eventType);
            payload.put("accountId", account.getId());
            payload.put("id", account.getId());
            payload.put("customerId", account.getCustomerId());
            payload.put("type", account.getType());
            payload.put("balance", account.getBalance());
            payload.put("createdAt", account.getCreatedAt());
            kafkaTemplate.send(topic, account.getId(), objectMapper.writeValueAsString(payload));
        } catch (Exception e) {
            log.warn("Kafka publish failed for account {}: {}", account.getId(), e.getMessage());
        }
    }
}
