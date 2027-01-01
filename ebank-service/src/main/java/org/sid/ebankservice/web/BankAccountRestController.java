package org.sid.ebankservice.web;

import org.sid.ebankservice.entities.BankAccount;
import org.sid.ebankservice.services.EbankService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
public class BankAccountRestController {
    /** Set by the gateway when the caller is a CLIENT: they may only use their own data. */
    private static final String CUSTOMER_HEADER = "X-Customer-Id";

    private final EbankService ebankService;

    public BankAccountRestController(EbankService ebankService) {
        this.ebankService = ebankService;
    }

    @GetMapping("/accounts")
    public List<BankAccount> getAllBankAccounts(
            @RequestHeader(value = CUSTOMER_HEADER, required = false) Long clientId) {
        return clientId == null ? ebankService.getAllBankAccounts() : ebankService.findByCustomerId(clientId);
    }

    @GetMapping("/accounts/{id}")
    public BankAccount findBankAccountById(
            @PathVariable String id,
            @RequestHeader(value = CUSTOMER_HEADER, required = false) Long clientId) {
        BankAccount account = ebankService.findBankAccountById(id);
        requireOwner(clientId, account.getCustomerId(), "Account not found");
        return account;
    }

    @GetMapping("/accounts/customer/{customerId}")
    public List<BankAccount> findByCustomerId(
            @PathVariable Long customerId,
            @RequestHeader(value = CUSTOMER_HEADER, required = false) Long clientId) {
        requireOwner(clientId, customerId, "Customer not found");
        return ebankService.findByCustomerId(customerId);
    }

    @PostMapping("/accounts")
    public BankAccount saveBankAccount(@RequestBody BankAccount account) {
        return ebankService.saveBankAccount(account);
    }

    private static void requireOwner(Long clientId, Long ownerId, String message) {
        if (clientId != null && !clientId.equals(ownerId)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, message);
        }
    }
}
