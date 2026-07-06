package com.nawres.plm.hook;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Stub for telling someone the state changed. A real version would send mail or
 * post to a queue; for now it just logs who we would have contacted.
 */
@Component
@Order(30)
public class NotificationHook implements TransitionHook {

    private static final Logger log = LoggerFactory.getLogger(NotificationHook.class);

    @Override
    public void afterTransition(ChangeRequest cr, ChangeState from, ChangeState to, String actor) {
        String recipient = cr.getAssignee() != null ? cr.getAssignee() : "nobody (no assignee set)";
        log.info("would notify {} that {} moved {} to {}", recipient, actor, cr.getNumber(), to);
    }
}
