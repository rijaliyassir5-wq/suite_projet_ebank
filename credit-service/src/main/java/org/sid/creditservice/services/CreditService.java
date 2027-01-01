package org.sid.creditservice.services;

import org.sid.creditservice.entities.Credit;
import org.sid.creditservice.repositories.CreditRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class CreditService {
    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_APPROVED = "APPROVED";
    public static final String STATUS_REJECTED = "REJECTED";
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_CLOSED = "CLOSED";

    private static final Set<String> TYPES = Set.of("PERSONNEL", "IMMOBILIER", "AUTO");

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
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Credit not found"));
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
        require(customerId != null, "Le client est obligatoire");
        require(amount > 0, "Le montant doit être supérieur à 0");
        require(interestRate >= 0, "Le taux ne peut pas être négatif");
        require(durationMonths > 0, "La durée doit être d'au moins un mois");
        require(type != null && TYPES.contains(type), "Le type doit être PERSONNEL, IMMOBILIER ou AUTO");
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
        return decide(id, STATUS_APPROVED);
    }

    @Tool(description = "Reject a credit by ID")
    public Credit rejectCredit(@ToolParam(description = "Credit ID") Long id) {
        return decide(id, STATUS_REJECTED);
    }

    /** Only a pending credit can be approved or rejected. */
    private Credit decide(Long id, String status) {
        Credit credit = findCreditById(id);
        if (!STATUS_PENDING.equals(credit.getStatus())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Ce crédit a déjà été traité (statut " + credit.getStatus() + ")");
        }
        credit.setStatus(status);
        credit = creditRepository.save(credit);
        notifyAnalytics(credit);
        return credit;
    }

    private static void require(boolean valid, String message) {
        if (!valid) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
        }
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