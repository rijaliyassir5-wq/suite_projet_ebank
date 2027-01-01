package org.sid.analyticsservice;

import org.junit.jupiter.api.Test;
import org.sid.analyticsservice.entities.AccountEventStat;
import org.sid.analyticsservice.entities.CreditStatSnapshot;
import org.sid.analyticsservice.repositories.AccountEventStatRepository;
import org.sid.analyticsservice.services.AnalyticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "eureka.client.enabled=false")
@Transactional
class DashboardTests {

    @Autowired AnalyticsService analytics;
    @Autowired AccountEventStatRepository events;

    @Test
    void aCreditIsCountedOnceWhateverItsStatusChanges() {
        record(1L, 10_000, "PENDING");
        record(1L, 10_000, "APPROVED");
        record(2L, 5_000, "PENDING");

        assertThat(analytics.getDashboard())
                .containsEntry("creditCount", 2)
                .containsEntry("totalCreditAmount", 15_000.0);
        assertThat(analytics.getCreditStats()).extracting(CreditStatSnapshot::getStatus)
                .containsExactlyInAnyOrder("APPROVED", "PENDING");
    }

    @Test
    void onlyTheLatestBalanceOfAnAccountIsCounted() {
        event("A", 100);
        event("A", 250);
        event("B", 50);

        assertThat(analytics.getDashboard())
                .containsEntry("totalEvents", 3)
                .containsEntry("totalBalanceObserved", 300.0);
    }

    private void record(Long creditId, double amount, String status) {
        analytics.recordCreditSnapshot(CreditStatSnapshot.builder()
                .creditId(creditId).customerId(1L).amount(amount).status(status).build());
    }

    private void event(String accountId, double balance) {
        events.save(AccountEventStat.builder().accountId(accountId).balance(balance).eventType("E").build());
    }
}
