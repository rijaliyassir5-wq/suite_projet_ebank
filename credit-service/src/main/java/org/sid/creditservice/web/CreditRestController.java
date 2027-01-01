package org.sid.creditservice.web;

import org.sid.creditservice.entities.Credit;
import org.sid.creditservice.services.CreditService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class CreditRestController {
    /** Set by the gateway when the caller is a CLIENT: they may only use their own data. */
    private static final String CUSTOMER_HEADER = "X-Customer-Id";

    private final CreditService creditService;

    public CreditRestController(CreditService creditService) {
        this.creditService = creditService;
    }

    @GetMapping("/credits")
    public List<Credit> getAllCredits(
            @RequestHeader(value = CUSTOMER_HEADER, required = false) Long clientId) {
        return clientId == null ? creditService.getAllCredits() : creditService.findCreditsByCustomerId(clientId);
    }

    @GetMapping("/credits/{id}")
    public Credit findCreditById(
            @PathVariable Long id,
            @RequestHeader(value = CUSTOMER_HEADER, required = false) Long clientId) {
        Credit credit = creditService.findCreditById(id);
        requireOwner(clientId, credit.getCustomerId(), "Credit not found");
        return credit;
    }

    @GetMapping("/credits/customer/{customerId}")
    public List<Credit> findCreditsByCustomerId(
            @PathVariable Long customerId,
            @RequestHeader(value = CUSTOMER_HEADER, required = false) Long clientId) {
        requireOwner(clientId, customerId, "Customer not found");
        return creditService.findCreditsByCustomerId(customerId);
    }

    @PostMapping("/credits")
    public Credit requestCredit(
            @RequestBody CreditRequest request,
            @RequestHeader(value = CUSTOMER_HEADER, required = false) Long clientId) {
        return creditService.requestCredit(
                clientId != null ? clientId : request.customerId(),
                request.amount(),
                request.interestRate(),
                request.durationMonths(),
                request.type());
    }

    @PutMapping("/credits/{id}/approve")
    public Credit approveCredit(@PathVariable Long id) {
        return creditService.approveCredit(id);
    }

    @PutMapping("/credits/{id}/reject")
    public Credit rejectCredit(@PathVariable Long id) {
        return creditService.rejectCredit(id);
    }

    private static void requireOwner(Long clientId, Long ownerId, String message) {
        if (clientId != null && !clientId.equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, message);
        }
    }

    public record CreditRequest(
            Long customerId,
            double amount,
            double interestRate,
            int durationMonths,
            String type) {
    }
}