package com.nawres.plm.web;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.domain.Priority;
import com.nawres.plm.service.AuditService;
import com.nawres.plm.service.ChangeRequestService;
import com.nawres.plm.web.dto.AuditEntryResponse;
import com.nawres.plm.web.dto.ChangeRequestResponse;
import com.nawres.plm.web.dto.CreateChangeRequestRequest;
import com.nawres.plm.web.dto.TransitionRequest;
import com.nawres.plm.web.dto.UpdateChangeRequestRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/change-requests")
public class ChangeRequestController {

    private final ChangeRequestService service;
    private final AuditService auditService;

    public ChangeRequestController(ChangeRequestService service, AuditService auditService) {
        this.service = service;
        this.auditService = auditService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChangeRequestResponse create(@Valid @RequestBody CreateChangeRequestRequest request,
                                        @RequestHeader(value = "X-User", required = false) String user) {
        ChangeRequest cr = service.create(
                request.getTitle(),
                request.getDescription(),
                request.getRequester(),
                request.getAssignee(),
                request.getAffectedItem(),
                request.getPriority(),
                resolveActor(user));
        return ChangeRequestResponse.from(cr);
    }

    @GetMapping("/{id}")
    public ChangeRequestResponse get(@PathVariable Long id) {
        return ChangeRequestResponse.from(service.get(id));
    }

    @GetMapping
    public List<ChangeRequestResponse> list(@RequestParam(required = false) ChangeState state,
                                            @RequestParam(required = false) Priority priority) {
        return service.list(state, priority).stream()
                .map(ChangeRequestResponse::from)
                .toList();
    }

    @PutMapping("/{id}")
    public ChangeRequestResponse update(@PathVariable Long id,
                                        @Valid @RequestBody UpdateChangeRequestRequest request,
                                        @RequestHeader(value = "X-User", required = false) String user) {
        ChangeRequest cr = service.update(
                id,
                request.getTitle(),
                request.getDescription(),
                request.getAssignee(),
                request.getPriority(),
                resolveActor(user));
        return ChangeRequestResponse.from(cr);
    }

    // State changes only happen here, never through the plain update above.
    @PostMapping("/{id}/transitions")
    public ChangeRequestResponse transition(@PathVariable Long id,
                                            @Valid @RequestBody TransitionRequest request,
                                            @RequestHeader(value = "X-User", required = false) String user) {
        ChangeRequest cr = service.transition(id, request.getTargetState(), resolveActor(user));
        return ChangeRequestResponse.from(cr);
    }

    @GetMapping("/{id}/audit")
    public List<AuditEntryResponse> audit(@PathVariable Long id) {
        service.get(id); // 404 if the change request does not exist
        return auditService.findFor(id).stream()
                .map(AuditEntryResponse::from)
                .toList();
    }

    // Hard delete. In a real change process you would cancel a request rather than
    // remove it, but a plain delete is handy while the data is throwaway.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    // TODO: real user identity should come from authentication. For now we trust an
    // X-User header and fall back to "anonymous" when it is missing.
    private static String resolveActor(String user) {
        return (user == null || user.isBlank()) ? "anonymous" : user;
    }
}
