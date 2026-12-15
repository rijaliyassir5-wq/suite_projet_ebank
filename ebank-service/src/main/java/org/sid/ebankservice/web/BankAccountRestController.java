package org.sid.ebankservice.web;

import org.sid.ebankservice.entities.BankAccount;
import org.sid.ebankservice.services.EbankService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class BankAccountRestController {
    private final EbankService ebankService;

    public BankAccountRestController(EbankService ebankService) {
        this.ebankService = ebankService;
    }

    @GetMapping("/accounts")
    public List<BankAccount> getAllBankAccounts() {
        return ebankService.getAllBankAccounts();
    }

    @GetMapping("/accounts/{id}")
    public BankAccount findBankAccountById(@PathVariable String id) {
        return ebankService.findBankAccountById(id);
    }

    @GetMapping("/accounts/customer/{customerId}")
    public List<BankAccount> findByCustomerId(@PathVariable Long customerId) {
        return ebankService.findByCustomerId(customerId);
    }

    @PostMapping("/accounts")
    public BankAccount saveBankAccount(@RequestBody BankAccount account) {
        return ebankService.saveBankAccount(account);
    }
}
