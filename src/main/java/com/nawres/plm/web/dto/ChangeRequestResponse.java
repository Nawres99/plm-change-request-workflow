package com.nawres.plm.web.dto;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.domain.Priority;

import java.time.Instant;

public record ChangeRequestResponse(
        Long id,
        String number,
        String title,
        String description,
        String requester,
        String assignee,
        String affectedItem,
        Priority priority,
        ChangeState state,
        Instant createdAt,
        Instant updatedAt) {

    public static ChangeRequestResponse from(ChangeRequest cr) {
        return new ChangeRequestResponse(
                cr.getId(),
                cr.getNumber(),
                cr.getTitle(),
                cr.getDescription(),
                cr.getRequester(),
                cr.getAssignee(),
                cr.getAffectedItem(),
                cr.getPriority(),
                cr.getState(),
                cr.getCreatedAt(),
                cr.getUpdatedAt());
    }
}
