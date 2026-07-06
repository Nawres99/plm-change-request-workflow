package com.nawres.plm.web;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.domain.Priority;
import com.nawres.plm.service.ChangeRequestService;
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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/change-requests")
public class ChangeRequestController {

    private final ChangeRequestService service;

    public ChangeRequestController(ChangeRequestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ChangeRequestResponse create(@Valid @RequestBody CreateChangeRequestRequest request) {
        ChangeRequest cr = service.create(
                request.getTitle(),
                request.getDescription(),
                request.getRequester(),
                request.getAssignee(),
                request.getAffectedItem(),
                request.getPriority());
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
                                        @Valid @RequestBody UpdateChangeRequestRequest request) {
        ChangeRequest cr = service.update(
                id,
                request.getTitle(),
                request.getDescription(),
                request.getAssignee(),
                request.getPriority());
        return ChangeRequestResponse.from(cr);
    }

    // State changes only happen here, never through the plain update above.
    @PostMapping("/{id}/transitions")
    public ChangeRequestResponse transition(@PathVariable Long id,
                                            @Valid @RequestBody TransitionRequest request) {
        ChangeRequest cr = service.transition(id, request.getTargetState());
        return ChangeRequestResponse.from(cr);
    }

    // Hard delete. In a real change process you would cancel a request rather than
    // remove it, but a plain delete is handy while the data is throwaway.
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
