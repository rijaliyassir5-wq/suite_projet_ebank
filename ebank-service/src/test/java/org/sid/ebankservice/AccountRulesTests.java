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
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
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

    /** The gateway sends X-Customer-Id for a client, and nothing for an adviser. */
    @Test
    void aClientOnlySeesTheirOwnAccounts() throws Exception {
        String own = accounts.findByCustomerId(2L).get(0).getId();
        String other = accounts.findByCustomerId(3L).get(0).getId();

        mvc.perform(get("/accounts").header("X-Customer-Id", 2))
                .andExpect(jsonPath("$.length()").value(5))
                .andExpect(jsonPath("$[?(@.customerId != 2)]").isEmpty());
        mvc.perform(get("/accounts/" + own).header("X-Customer-Id", 2)).andExpect(status().isOk());
        mvc.perform(get("/accounts/" + other).header("X-Customer-Id", 2)).andExpect(status().isNotFound());
        mvc.perform(get("/accounts/customer/3").header("X-Customer-Id", 2)).andExpect(status().isNotFound());
        mvc.perform(get("/accounts/" + other)).andExpect(status().isOk());
    }

    @Test
    void anUnknownAccountIsNotFound() throws Exception {
        mvc.perform(get("/accounts/unknown")).andExpect(status().isNotFound());
    }
}
