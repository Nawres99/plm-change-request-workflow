package com.nawres.plm.web.dto;

import com.nawres.plm.domain.AuditAction;
import com.nawres.plm.domain.AuditEntry;
import com.nawres.plm.domain.ChangeState;

import java.time.Instant;

public record AuditEntryResponse(
        Long id,
        String actor,
        AuditAction action,
        ChangeState fromState,
        ChangeState toState,
        String details,
        Instant createdAt) {

    public static AuditEntryResponse from(AuditEntry e) {
        return new AuditEntryResponse(
                e.getId(),
                e.getActor(),
                e.getAction(),
                e.getFromState(),
                e.getToState(),
                e.getDetails(),
                e.getCreatedAt());
    }
}
