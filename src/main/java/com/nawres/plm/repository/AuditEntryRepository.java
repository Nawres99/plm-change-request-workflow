package com.nawres.plm.repository;

import com.nawres.plm.domain.AuditEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuditEntryRepository extends JpaRepository<AuditEntry, Long> {

    // Newest first. The id is a tiebreaker for entries written in the same instant.
    List<AuditEntry> findByChangeRequestIdOrderByCreatedAtDescIdDesc(Long changeRequestId);

    void deleteByChangeRequestId(Long changeRequestId);
}
