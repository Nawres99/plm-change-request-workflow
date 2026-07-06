package com.nawres.plm.service;

import com.nawres.plm.domain.AuditAction;
import com.nawres.plm.domain.AuditEntry;
import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.repository.AuditEntryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AuditService {

    private final AuditEntryRepository repository;

    public AuditService(AuditEntryRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void record(ChangeRequest cr, AuditAction action, ChangeState from, ChangeState to,
                       String actor, String details) {
        repository.save(new AuditEntry(cr, actor, action, from, to, details));
    }

    @Transactional(readOnly = true)
    public List<AuditEntry> findFor(Long changeRequestId) {
        return repository.findByChangeRequestIdOrderByCreatedAtDescIdDesc(changeRequestId);
    }

    @Transactional
    public void deleteFor(Long changeRequestId) {
        repository.deleteByChangeRequestId(changeRequestId);
    }
}
