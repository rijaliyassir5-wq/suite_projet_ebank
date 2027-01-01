package org.sid.creditservice;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.sid.creditservice.entities.Credit;
import org.sid.creditservice.repositories.CreditRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "eureka.client.enabled=false")
@AutoConfigureMockMvc
class CreditRulesTests {

    @Autowired MockMvc mvc;
    @Autowired CreditRepository credits;

    @ParameterizedTest
    @CsvSource({"approve, APPROVED", "reject, REJECTED"})
    void aPendingCreditCanBeDecided(String action, String expected) throws Exception {
        mvc.perform(put("/credits/{id}/{action}", credit("PENDING"), action))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(expected));
    }

    @ParameterizedTest
    @CsvSource({"REJECTED, approve", "APPROVED, reject", "ACTIVE, reject", "CLOSED, approve"})
    void aDecidedCreditCannotBeDecidedAgain(String current, String action) throws Exception {
        Long id = credit(current);
        mvc.perform(put("/credits/{id}/{action}", id, action)).andExpect(status().isConflict());
        assertThat(credits.findById(id).orElseThrow().getStatus()).isEqualTo(current);
    }

    @Test
    void anUnknownCreditIsNotFound() throws Exception {
        mvc.perform(get("/credits/999999")).andExpect(status().isNotFound());
    }

    @Test
    void aValidRequestIsPending() throws Exception {
        mvc.perform(request("1", "10000", "4.5", "24", "AUTO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));
    }

    @ParameterizedTest
    @CsvSource({
            "null, 10000, 4.5, 24, AUTO",
            "1, -5, 4.5, 24, AUTO",
            "1, 0, 4.5, 24, AUTO",
            "1, 10000, -1, 24, AUTO",
            "1, 10000, 4.5, 0, AUTO",
            "1, 10000, 4.5, 24, YACHT"
    })
    void anInvalidRequestIsRefusedWithAReason(String customer, String amount, String rate, String months, String type)
            throws Exception {
        long before = credits.count();
        mvc.perform(request(customer, amount, rate, months, type))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").isNotEmpty());
        assertThat(credits.count()).isEqualTo(before);
    }

    /** The gateway sends X-Customer-Id for a client, and nothing for an adviser. */
    @Test
    void aClientOnlySeesTheirOwnCredits() throws Exception {
        Long theirs = credits.save(Credit.builder().customerId(501L).status("PENDING").build()).getId();
        Long other = credits.save(Credit.builder().customerId(502L).status("PENDING").build()).getId();

        mvc.perform(get("/credits").header("X-Customer-Id", 501))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(theirs));
        mvc.perform(get("/credits/" + theirs).header("X-Customer-Id", 501)).andExpect(status().isOk());
        mvc.perform(get("/credits/" + other).header("X-Customer-Id", 501)).andExpect(status().isNotFound());
        mvc.perform(get("/credits/customer/502").header("X-Customer-Id", 501)).andExpect(status().isNotFound());
        mvc.perform(get("/credits/" + other)).andExpect(status().isOk());
    }

    @Test
    void aClientCanOnlyRequestACreditForThemselves() throws Exception {
        mvc.perform(request("1", "10000", "4.5", "24", "AUTO").header("X-Customer-Id", 503))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.customerId").value(503));
    }

    private org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder request(
            String customer, String amount, String rate, String months, String type) {
        return post("/credits").contentType(MediaType.APPLICATION_JSON).content("""
                {"customerId":%s,"amount":%s,"interestRate":%s,"durationMonths":%s,"type":"%s"}
                """.formatted(customer, amount, rate, months, type));
    }

    private Long credit(String status) {
        return credits.save(Credit.builder().customerId(1L).amount(1000).durationMonths(12)
                .type("AUTO").status(status).build()).getId();
    }
}
