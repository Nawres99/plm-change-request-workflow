package com.nawres.plm.hook;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.service.TransitionValidationException;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

/**
 * Business rules that decide whether a request is ready for a given state. These
 * used to live in the service; they moved here so all the transition logic sits
 * together. This runs first so a rejected move never triggers the other hooks.
 */
@Component
@Order(10)
public class ValidationHook implements TransitionHook {

    @Override
    public void beforeTransition(ChangeRequest cr, ChangeState target) {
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
                // RELEASED can only come from APPROVED, which the lifecycle map already
                // enforces, so there is nothing extra to check here.
            }
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
