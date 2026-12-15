package org.sid.analyticsservice.kafka;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.sid.analyticsservice.entities.AccountEventStat;
import org.sid.analyticsservice.repositories.AccountEventStatRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Date;

/**
 * Traitement type Kafka Streams des événements comptes (agrégats dans
 * {@link org.sid.analyticsservice.services.AnalyticsService#getDashboard()}).
 * Activer avec {@code analytics.kafka.enabled=true} + broker Kafka.
 */
@Component
@ConditionalOnProperty(name = "analytics.kafka.enabled", havingValue = "true", matchIfMissing = true)
public class AccountEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(AccountEventConsumer.class);

    private final AccountEventStatRepository accountEventStatRepository;
    private final ObjectMapper objectMapper;

    public AccountEventConsumer(
            AccountEventStatRepository accountEventStatRepository,
            ObjectMapper objectMapper) {
        this.accountEventStatRepository = accountEventStatRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "${ebank.kafka.topic}")
    public void onMessage(String payload) {
        try {
            JsonNode root = objectMapper.readTree(payload);
            AccountEventStat stat = AccountEventStat.builder()
                    .accountId(textOrNull(root, "accountId", "id"))
                    .customerId(longOrNull(root, "customerId"))
                    .type(textOrNull(root, "type"))
                    .balance(doubleOrZero(root, "balance"))
                    .eventType(textOrNull(root, "eventType", "event"))
                    .receivedAt(new Date())
                    .build();
            accountEventStatRepository.save(stat);
        } catch (Exception e) {
            log.warn("Failed to process account event payload: {}", e.getMessage());
        }
    }

    private static String textOrNull(JsonNode root, String... fields) {
        for (String field : fields) {
            JsonNode node = root.get(field);
            if (node != null && !node.isNull()) {
                return node.asText();
            }
        }
        return null;
    }

    private static Long longOrNull(JsonNode root, String field) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull()) {
            return null;
        }
        if (node.isNumber()) {
            return node.longValue();
        }
        try {
            return Long.parseLong(node.asText());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static double doubleOrZero(JsonNode root, String field) {
        JsonNode node = root.get(field);
        if (node == null || node.isNull()) {
            return 0.0;
        }
        if (node.isNumber()) {
            return node.doubleValue();
        }
        try {
            return Double.parseDouble(node.asText());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }
}