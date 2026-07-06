package com.nawres.plm.domain;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Lifecycle states of a change request and the moves allowed between them.
 *
 * <p>The normal path is DRAFT -&gt; IN_REVIEW -&gt; APPROVED -&gt; RELEASED. A
 * request in review can also be REJECTED, and a draft or in-review request can
 * be CANCELLED. Anything not listed here is refused by the service.
 */
public enum ChangeState {
    DRAFT,
    IN_REVIEW,
    APPROVED,
    RELEASED,
    REJECTED,
    CANCELLED;

    private static final Map<ChangeState, Set<ChangeState>> ALLOWED = new EnumMap<>(ChangeState.class);

    static {
        ALLOWED.put(DRAFT, EnumSet.of(IN_REVIEW, CANCELLED));
        ALLOWED.put(IN_REVIEW, EnumSet.of(APPROVED, REJECTED, CANCELLED));
        ALLOWED.put(APPROVED, EnumSet.of(RELEASED));
        ALLOWED.put(RELEASED, EnumSet.noneOf(ChangeState.class));
        ALLOWED.put(REJECTED, EnumSet.noneOf(ChangeState.class));
        ALLOWED.put(CANCELLED, EnumSet.noneOf(ChangeState.class));
    }

    /** The states this one is allowed to move to. May be empty for terminal states. */
    public Set<ChangeState> allowedTargets() {
        return ALLOWED.getOrDefault(this, EnumSet.noneOf(ChangeState.class));
    }

    public boolean canTransitionTo(ChangeState target) {
        return allowedTargets().contains(target);
    }
}
