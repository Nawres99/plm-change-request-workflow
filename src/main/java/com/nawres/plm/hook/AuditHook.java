package com.nawres.plm.hook;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Records that a transition happened. For now it only logs; stage 4 turns this into
 * a real audit trail written to the database.
 */
@Component
@Order(20)
public class AuditHook implements TransitionHook {

    private static final Logger log = LoggerFactory.getLogger(AuditHook.class);

    @Override
    public void afterTransition(ChangeRequest cr, ChangeState from, ChangeState to) {
        log.info("audit: {} moved from {} to {}", cr.getNumber(), from, to);
    }
}
