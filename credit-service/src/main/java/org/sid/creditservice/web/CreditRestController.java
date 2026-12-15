package org.sid.creditservice.web;

import org.sid.creditservice.entities.Credit;
import org.sid.creditservice.services.CreditService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class CreditRestController {
    private final CreditService creditService;

    public CreditRestController(CreditService creditService) {
        this.creditService = creditService;
    }

    @GetMapping("/credits")
    public List<Credit> getAllCredits() {
        return creditService.getAllCredits();
    }

    @GetMapping("/credits/{id}")
    public Credit findCreditById(@PathVariable Long id) {
        return creditService.findCreditById(id);
    }

    @GetMapping("/credits/customer/{customerId}")
    public List<Credit> findCreditsByCustomerId(@PathVariable Long customerId) {
        return creditService.findCreditsByCustomerId(customerId);
    }

    @PostMapping("/credits")
    public Credit requestCredit(@RequestBody CreditRequest request) {
        return creditService.requestCredit(
                request.customerId(),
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

    public record CreditRequest(
            Long customerId,
            double amount,
            double interestRate,
            int durationMonths,
            String type) {
    }
}