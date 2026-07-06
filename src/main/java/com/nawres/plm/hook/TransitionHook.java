package com.nawres.plm.hook;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;

/**
 * A hook that runs around a change request state transition.
 *
 * <p>{@code beforeTransition} runs while the request is still in its old state and
 * can veto the move by throwing. {@code afterTransition} runs once the new state is
 * set and is meant for side effects such as auditing or notifications; it also gets
 * the actor who triggered the move.
 *
 * <p>This is the same idea as ENOVIA firing JPO triggers on a lifecycle promote or
 * demote: code that hangs off the state change without the caller having to know
 * about it.
 *
 * <p>Hooks are ordinary Spring beans. They are picked up automatically and run in
 * {@link org.springframework.core.annotation.Order} order.
 */
public interface TransitionHook {

    default void beforeTransition(ChangeRequest changeRequest, ChangeState target) {
        // no-op by default
    }

    default void afterTransition(ChangeRequest changeRequest, ChangeState from, ChangeState to, String actor) {
        // no-op by default
    }
}
