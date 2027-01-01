package org.sid.ebankservice;

import org.junit.jupiter.api.Test;
import org.sid.ebankservice.clients.CustomerRestClient;
import org.sid.ebankservice.entities.BankAccount;
import org.sid.ebankservice.model.Customer;
import org.sid.ebankservice.repositories.BankAccountRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class AccountRulesTests {

    @Autowired MockMvc mvc;
    @Autowired BankAccountRepository accounts;
    @MockitoBean CustomerRestClient customers;

    @Test
    void creatingAnAccountNeverOverwritesAnExistingOne() throws Exception {
        when(customers.getCustomerById(1L)).thenReturn(new Customer(1L, "Iman", "iman@gmail.com"));
        BankAccount existing = accounts.findAll().get(0);
        double balance = existing.getBalance();
        long count = accounts.count();

        mvc.perform(post("/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":\"" + existing.getId() + "\",\"balance\":9999999,\"type\":\"SAVING\",\"customerId\":1}"))
                .andExpect(status().isOk());

        assertThat(accounts.findById(existing.getId()).orElseThrow().getBalance()).isEqualTo(balance);
        assertThat(accounts.count()).isEqualTo(count + 1);
    }

    @Test
    void anAccountNeedsAKnownCustomer() throws Exception {
        when(customers.getCustomerById(99L)).thenReturn(new Customer(99L, "Not available", "Not available"));
        mvc.perform(post("/accounts").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"balance\":10,\"type\":\"SAVING\",\"customerId\":99}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void anUnknownAccountIsNotFound() throws Exception {
        mvc.perform(get("/accounts/unknown")).andExpect(status().isNotFound());
    }
}
