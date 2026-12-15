package org.sid.creditservice.services;

import org.sid.creditservice.entities.Credit;
import org.sid.creditservice.repositories.CreditRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class CreditService {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_CLOSED = "CLOSED";

    private final CreditRepository creditRepository;
    private final RestClient restClient;
    private final String analyticsServiceUrl;

    public CreditService(
            CreditRepository creditRepository,
            RestClient.Builder restClientBuilder,
            @Value("${analytics.service.url}") String analyticsServiceUrl) {
        this.creditRepository = creditRepository;
        this.restClient = restClientBuilder.build();
        this.analyticsServiceUrl = analyticsServiceUrl;
    }

    @Tool(description = "Get all credits")
    public List<Credit> getAllCredits() {
        return creditRepository.findAll();
    }

    @Tool(description = "Find credit by ID")
    public Credit findCreditById(@ToolParam(description = "Credit ID") Long id) {
        return creditRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Credit not found"));
    }

    @Tool(description = "Find credits by customer ID")
    public List<Credit> findCreditsByCustomerId(@ToolParam(description = "Customer ID") Long customerId) {
        return creditRepository.findByCustomerId(customerId);
    }

    @Tool(description = "Request a new credit")
    public Credit requestCredit(
            @ToolParam(description = "Customer ID") Long customerId,
            @ToolParam(description = "Amount") double amount,
            @ToolParam(description = "Interest rate") double interestRate,
            @ToolParam(description = "Duration in months") int durationMonths,
            @ToolParam(description = "Type: PERSONNEL, IMMOBILIER, or AUTO") String type) {
        Credit credit = Credit.builder()
                .customerId(customerId)
                .amount(amount)
                .interestRate(interestRate)
                .durationMonths(durationMonths)
                .type(type)
                .status(STATUS_PENDING)
                .createdAt(new Date())
                .build();
        credit = creditRepository.save(credit);
        notifyAnalytics(credit);
        return credit;
    }

    @Tool(description = "Approve a credit by ID")
    public Credit approveCredit(@ToolParam(description = "Credit ID") Long id) {
        Credit credit = findCreditById(id);
        credit.setStatus(STATUS_APPROVED);
        credit = creditRepository.save(credit);
        notifyAnalytics(credit);
        return credit;
    }

    @Tool(description = "Reject a credit by ID")
    public Credit rejectCredit(@ToolParam(description = "Credit ID") Long id) {
        Credit credit = findCreditById(id);
        credit.setStatus(STATUS_REJECTED);
        credit = creditRepository.save(credit);
        notifyAnalytics(credit);
        return credit;
    }

    void notifyAnalytics(Credit credit) {
        try {
            Map<String, Object> body = new HashMap<>();
            body.put("creditId", credit.getId());
            body.put("customerId", credit.getCustomerId());
            body.put("amount", credit.getAmount());
            body.put("status", credit.getStatus());
            body.put("receivedAt", new Date());
            restClient.post()
                    .uri(analyticsServiceUrl + "/api/analytics/credits")
                    .body(body)
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception ignored) {
        }
    }
}