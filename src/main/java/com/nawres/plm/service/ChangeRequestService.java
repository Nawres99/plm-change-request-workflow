package com.nawres.plm.service;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.domain.Priority;
import com.nawres.plm.repository.ChangeRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChangeRequestService {

    private final ChangeRequestRepository repository;

    public ChangeRequestService(ChangeRequestRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public ChangeRequest create(String title, String description, String requester,
                                String assignee, String affectedItem, Priority priority) {
        ChangeRequest cr = new ChangeRequest(title, description, requester, affectedItem, priority);
        cr.setAssignee(assignee);
        cr = repository.save(cr); // save first so the id is generated

        // Derive the readable number from the generated id. It is simple and unique.
        // TODO: real PLM tools allocate change numbers from a dedicated sequence that
        // is independent of the database primary key. This is good enough for learning.
        cr.setNumber(String.format("ECR-%06d", cr.getId()));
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
    public ChangeRequest update(Long id, String title, String description, String assignee, Priority priority) {
        ChangeRequest cr = get(id);
        // Only the fields a user is allowed to edit. State is not touched here; it
        // changes through the transition method below. affectedItem and requester
        // are set at creation time and left alone.
        cr.setTitle(title);
        cr.setDescription(description);
        cr.setAssignee(assignee);
        cr.setPriority(priority);
        return cr;
    }

    @Transactional
    public void delete(Long id) {
        ChangeRequest cr = get(id);
        repository.delete(cr);
    }

    /**
     * Move a change request to a new state. First the lifecycle map decides whether
     * the move is structurally allowed, then the per-transition business rules run.
     */
    @Transactional
    public ChangeRequest transition(Long id, ChangeState target) {
        ChangeRequest cr = get(id);
        ChangeState from = cr.getState();

        if (!from.canTransitionTo(target)) {
            throw new IllegalTransitionException(from, target);
        }
        validateTransition(cr, target);

        cr.setState(target);
        return cr;
    }

    // Business rules that go beyond "is this move on the map". In stage 3 this moves
    // into a TransitionHook so it sits next to the other hooks.
    private void validateTransition(ChangeRequest cr, ChangeState target) {
        switch (target) {
            case IN_REVIEW -> {
                if (isBlank(cr.getDescription()) || isBlank(cr.getAffectedItem())) {
                    throw new TransitionValidationException(
                            "A change request needs a description and an affected item before review");
                }
            }
            case APPROVED -> {
                if (isBlank(cr.getAssignee())) {
                    throw new TransitionValidationException("An assignee is required before approval");
                }
                if (cr.getAssignee().equals(cr.getRequester())) {
                    throw new TransitionValidationException(
                            "The assignee must be different from the requester");
                }
            }
            default -> {
                // RELEASED can only come from APPROVED, which the lifecycle map already enforces,
                // so there is nothing extra to check here.
            }
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
