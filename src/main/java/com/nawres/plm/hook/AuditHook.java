package com.nawres.plm.hook;

import com.nawres.plm.domain.AuditAction;
import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.service.AuditService;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Writes an audit row whenever a request changes state. This runs inside the same
 * transaction as the transition, so the state change and its audit entry are saved
 * together or not at all.
 */
@Component
@Order(20)
public class AuditHook implements TransitionHook {

    private final AuditService auditService;

    public AuditHook(AuditService auditService) {
        this.auditService = auditService;
    }

    @Override
    public void afterTransition(ChangeRequest cr, ChangeState from, ChangeState to, String actor) {
        auditService.record(cr, AuditAction.TRANSITIONED, from, to, actor, null);
    }
}
