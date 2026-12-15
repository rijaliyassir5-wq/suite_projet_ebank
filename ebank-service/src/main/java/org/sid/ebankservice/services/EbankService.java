package org.sid.ebankservice.services;

import org.sid.ebankservice.clients.CustomerRestClient;
import org.sid.ebankservice.entities.BankAccount;
import org.sid.ebankservice.kafka.AccountEventPublisher;
import org.sid.ebankservice.model.Customer;
import org.sid.ebankservice.repositories.BankAccountRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
public class EbankService {
    private final BankAccountRepository bankAccountRepository;
    private final CustomerRestClient customerRestClient;
    private final AccountEventPublisher accountEventPublisher;

    public EbankService(
            BankAccountRepository bankAccountRepository,
            CustomerRestClient customerRestClient,
            AccountEventPublisher accountEventPublisher) {
        this.bankAccountRepository = bankAccountRepository;
        this.customerRestClient = customerRestClient;
        this.accountEventPublisher = accountEventPublisher;
    }

    @Tool(description = "Get all bank accounts")
    public List<BankAccount> getAllBankAccounts() {
        return bankAccountRepository.findAll();
    }

    @Tool(description = "Get bank account by ID")
    public BankAccount findBankAccountById(@ToolParam(description = "Bank account ID") String id) {
        BankAccount bankAccount = bankAccountRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Account not found"));
        bankAccount.setCustomer(customerRestClient.getCustomerById(bankAccount.getCustomerId()));
        return bankAccount;
    }

    @Tool(description = "Get bank accounts by customer ID")
    public List<BankAccount> findByCustomerId(@ToolParam(description = "Customer ID") Long customerId) {
        return bankAccountRepository.findByCustomerId(customerId);
    }

    @Tool(description = "Save a bank account. Provide balance, type (CURRENT or SAVING) and customerId")
    public BankAccount saveBankAccount(@ToolParam(description = "Bank account with balance, type and customerId") BankAccount account) {
        try {
            Customer customer = customerRestClient.getCustomerById(account.getCustomerId());
            if (customer == null || "Not available".equals(customer.getName())) {
                throw new RuntimeException("Customer not found");
            }
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
        boolean created = account.getId() == null || account.getId().isBlank();
        if (created) {
            account.setId(UUID.randomUUID().toString());
        }
        if (account.getCreatedAt() == null) {
            account.setCreatedAt(new Date());
        }
        BankAccount saved = bankAccountRepository.save(account);
        accountEventPublisher.publish(created ? "ACCOUNT_CREATED" : "ACCOUNT_UPDATED", saved);
        return saved;
    }
}
