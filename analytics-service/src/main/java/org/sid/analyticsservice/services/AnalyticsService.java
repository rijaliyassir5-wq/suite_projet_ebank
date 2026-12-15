package org.sid.analyticsservice.services;

import org.sid.analyticsservice.entities.AccountEventStat;
import org.sid.analyticsservice.entities.CreditStatSnapshot;
import org.sid.analyticsservice.repositories.AccountEventStatRepository;
import org.sid.analyticsservice.repositories.CreditStatSnapshotRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AnalyticsService {
    private final AccountEventStatRepository accountEventStatRepository;
    private final CreditStatSnapshotRepository creditStatSnapshotRepository;

    public AnalyticsService(
            AccountEventStatRepository accountEventStatRepository,
            CreditStatSnapshotRepository creditStatSnapshotRepository) {
        this.accountEventStatRepository = accountEventStatRepository;
        this.creditStatSnapshotRepository = creditStatSnapshotRepository;
    }

    @Tool(description = "Get analytics dashboard summary")
    public Map<String, Object> getDashboard() {
        List<AccountEventStat> events = accountEventStatRepository.findAll();
        List<CreditStatSnapshot> credits = creditStatSnapshotRepository.findAll();

        Map<String, Long> eventsByType = events.stream()
                .collect(Collectors.groupingBy(
                        e -> e.getEventType() != null ? e.getEventType() : "UNKNOWN",
                        LinkedHashMap::new,
                        Collectors.counting()));

        double totalBalanceObserved = events.stream().mapToDouble(AccountEventStat::getBalance).sum();
        double totalCreditAmount = credits.stream().mapToDouble(CreditStatSnapshot::getAmount).sum();

        Map<String, Object> dashboard = new HashMap<>();
        dashboard.put("totalEvents", events.size());
        dashboard.put("totalBalanceObserved", totalBalanceObserved);
        dashboard.put("eventsByType", eventsByType);
        dashboard.put("creditCount", credits.size());
        dashboard.put("totalCreditAmount", totalCreditAmount);
        dashboard.put("recentEvents", getRecentAccountEvents());
        return dashboard;
    }

    @Tool(description = "Get recent account events")
    public List<AccountEventStat> getRecentAccountEvents() {
        return accountEventStatRepository.findTop20ByOrderByReceivedAtDesc();
    }

    @Tool(description = "Get all credit stat snapshots")
    public List<CreditStatSnapshot> getCreditStats() {
        return creditStatSnapshotRepository.findAll();
    }

    public CreditStatSnapshot recordCreditSnapshot(CreditStatSnapshot snapshot) {
        if (snapshot.getReceivedAt() == null) {
            snapshot.setReceivedAt(new java.util.Date());
        }
        return creditStatSnapshotRepository.save(snapshot);
    }
}