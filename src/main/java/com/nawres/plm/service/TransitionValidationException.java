package com.nawres.plm.service;

/**
 * Thrown when a transition is allowed by the lifecycle but the change request
 * does not meet the business rules for it, e.g. moving to review with no
 * description.
 */
public class TransitionValidationException extends RuntimeException {

    public TransitionValidationException(String message) {
        super(message);
    }
}
