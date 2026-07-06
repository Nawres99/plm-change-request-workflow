package com.nawres.plm.service;

import com.nawres.plm.domain.ChangeState;

/** Thrown when a requested state change is not allowed by the lifecycle. */
public class IllegalTransitionException extends RuntimeException {

    public IllegalTransitionException(ChangeState from, ChangeState target) {
        super("Cannot move from " + from + " to " + target
                + ". Allowed from " + from + ": " + from.allowedTargets());
    }
}
