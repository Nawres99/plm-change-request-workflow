package com.nawres.plm.web.dto;

import com.nawres.plm.domain.Priority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class CreateChangeRequestRequest {

    @NotBlank
    private String title;

    // Optional at creation. A draft can be incomplete; description becomes
    // mandatory only when the request moves to review (stage 2).
    private String description;

    @NotBlank
    private String requester;

    private String assignee;

    private String affectedItem;

    @NotNull
    private Priority priority;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequester() {
        return requester;
    }

    public void setRequester(String requester) {
        this.requester = requester;
    }

    public String getAssignee() {
        return assignee;
    }

    public void setAssignee(String assignee) {
        this.assignee = assignee;
    }

    public String getAffectedItem() {
        return affectedItem;
    }

    public void setAffectedItem(String affectedItem) {
        this.affectedItem = affectedItem;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }
}
