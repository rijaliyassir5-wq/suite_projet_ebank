package org.sid.analyticsservice.repositories;

import org.sid.analyticsservice.entities.CreditStatSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CreditStatSnapshotRepository extends JpaRepository<CreditStatSnapshot, Long> {
}