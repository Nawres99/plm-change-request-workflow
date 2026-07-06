package com.nawres.plm.domain;

/**
 * Lifecycle states of a change request.
 *
 * <p>New requests start in {@link #DRAFT}. The allowed moves between states and
 * the rules around them are added in stage 2; for now this is just the set of
 * states a request can be in.
 */
public enum ChangeState {
    DRAFT,
    IN_REVIEW,
    APPROVED,
    RELEASED,
    REJECTED,
    CANCELLED
}
