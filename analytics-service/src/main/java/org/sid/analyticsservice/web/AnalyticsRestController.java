package org.sid.analyticsservice.web;

import org.sid.analyticsservice.entities.AccountEventStat;
import org.sid.analyticsservice.entities.CreditStatSnapshot;
import org.sid.analyticsservice.services.AnalyticsService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
public class AnalyticsRestController {
    private final AnalyticsService analyticsService;

    public AnalyticsRestController(AnalyticsService analyticsService) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/dashboard")
    public Map<String, Object> getDashboard() {
        return analyticsService.getDashboard();
    }

    @GetMapping("/events")
    public List<AccountEventStat> getRecentAccountEvents() {
        return analyticsService.getRecentAccountEvents();
    }

    @PostMapping("/credits")
    public CreditStatSnapshot recordCreditSnapshot(@RequestBody CreditStatSnapshot snapshot) {
        return analyticsService.recordCreditSnapshot(snapshot);
    }

    @GetMapping("/credits")
    public List<CreditStatSnapshot> getCreditStats() {
        return analyticsService.getCreditStats();
    }
}