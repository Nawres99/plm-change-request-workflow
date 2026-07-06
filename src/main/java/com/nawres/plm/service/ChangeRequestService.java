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
        // changes through the transition endpoint (stage 2). affectedItem and
        // requester are set at creation time and left alone.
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
}
