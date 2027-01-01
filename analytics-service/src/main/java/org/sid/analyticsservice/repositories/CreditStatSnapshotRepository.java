package org.sid.analyticsservice.repositories;

import org.sid.analyticsservice.entities.CreditStatSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CreditStatSnapshotRepository extends JpaRepository<CreditStatSnapshot, Long> {
    Optional<CreditStatSnapshot> findFirstByCreditId(Long creditId);
}