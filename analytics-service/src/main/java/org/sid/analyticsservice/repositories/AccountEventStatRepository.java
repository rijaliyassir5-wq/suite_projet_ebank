package org.sid.analyticsservice.repositories;

import org.sid.analyticsservice.entities.AccountEventStat;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AccountEventStatRepository extends JpaRepository<AccountEventStat, Long> {
    List<AccountEventStat> findTop20ByOrderByReceivedAtDesc();
}