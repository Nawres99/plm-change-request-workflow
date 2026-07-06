package com.nawres.plm.service;

import com.nawres.plm.domain.AuditAction;
import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.domain.Priority;
import com.nawres.plm.hook.TransitionHook;
import com.nawres.plm.repository.ChangeRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChangeRequestService {

    private final ChangeRequestRepository repository;
    private final AuditService auditService;
    private final List<TransitionHook> hooks;

    // Spring injects every TransitionHook bean here, already sorted by @Order.
    public ChangeRequestService(ChangeRequestRepository repository, AuditService auditService,
                                List<TransitionHook> hooks) {
        this.repository = repository;
        this.auditService = auditService;
        this.hooks = hooks;
    }

    @Transactional
    public ChangeRequest create(String title, String description, String requester, String assignee,
                                String affectedItem, Priority priority, String actor) {
        ChangeRequest cr = new ChangeRequest(title, description, requester, affectedItem, priority);
        cr.setAssignee(assignee);
        cr = repository.save(cr); // save first so the id is generated

        // Derive the readable number from the generated id. It is simple and unique.
        // TODO: real PLM tools allocate change numbers from a dedicated sequence that
        // is independent of the database primary key. This is good enough for learning.
        cr.setNumber(String.format("ECR-%06d", cr.getId()));

        auditService.record(cr, AuditAction.CREATED, null, cr.getState(), actor, null);
        return cr;
    }

    @Transactional(readOnly = true)
    public ChangeRequest get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ChangeRequestNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public List<ChangeRequest> list(ChangeState state, Priority priority) {
        // Both filters are optional. Two nullable filters means four cases, which is
        // already a bit clumsy.
        // TODO: replace with a JPA Specification once there are more filters than this.
        if (state != null && priority != null) {
            return repository.findByStateAndPriority(state, priority);
        }
        if (state != null) {
            return repository.findByState(state);
        }
        if (priority != null) {
            return repository.findByPriority(priority);
        }
        return repository.findAll();
    }

    @Transactional
    public ChangeRequest update(Long id, String title, String description, String assignee,
                                Priority priority, String actor) {
        ChangeRequest cr = get(id);
        // Only the fields a user is allowed to edit. State is not touched here; it
        // changes through the transition method below. affectedItem and requester
        // are set at creation time and left alone.
        cr.setTitle(title);
        cr.setDescription(description);
        cr.setAssignee(assignee);
        cr.setPriority(priority);

        auditService.record(cr, AuditAction.UPDATED, null, null, actor, "change request edited");
        return cr;
    }

    @Transactional
    public void delete(Long id) {
        ChangeRequest cr = get(id);
        // Drop the history too. In a real system you would keep the audit trail and
        // cancel the request instead of deleting it, but this is a dev convenience.
        auditService.deleteFor(id);
        repository.delete(cr);
    }

    /**
     * Move a change request to a new state. The lifecycle map decides whether the
     * move is structurally allowed, then the before-hooks can veto it, then the state
     * changes and the after-hooks run their side effects (audit, notification).
     */
    @Transactional
    public ChangeRequest transition(Long id, ChangeState target, String actor) {
        ChangeRequest cr = get(id);
        ChangeState from = cr.getState();

        if (!from.canTransitionTo(target)) {
            throw new IllegalTransitionException(from, target);
        }

        for (TransitionHook hook : hooks) {
            hook.beforeTransition(cr, target);
        }

        cr.setState(target);

        for (TransitionHook hook : hooks) {
            hook.afterTransition(cr, from, target, actor);
        }
        return cr;
    }
}
