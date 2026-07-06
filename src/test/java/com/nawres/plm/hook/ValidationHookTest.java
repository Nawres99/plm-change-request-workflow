package com.nawres.plm.hook;

import com.nawres.plm.domain.ChangeRequest;
import com.nawres.plm.domain.ChangeState;
import com.nawres.plm.domain.Priority;
import com.nawres.plm.service.TransitionValidationException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ValidationHookTest {

    private final ValidationHook hook = new ValidationHook();

    @Test
    void reviewNeedsDescriptionAndAffectedItem() {
        ChangeRequest cr = new ChangeRequest("bracket fix", null, "alice", null, Priority.LOW);
        assertThatThrownBy(() -> hook.beforeTransition(cr, ChangeState.IN_REVIEW))
                .isInstanceOf(TransitionValidationException.class);
    }

    @Test
    void reviewPassesWhenComplete() {
        ChangeRequest cr = new ChangeRequest("bracket fix", "holes off by 2mm", "alice", "bracket-A", Priority.LOW);
        assertThatCode(() -> hook.beforeTransition(cr, ChangeState.IN_REVIEW))
                .doesNotThrowAnyException();
    }

    @Test
    void approvalNeedsAnAssignee() {
        ChangeRequest cr = new ChangeRequest("bracket fix", "holes off by 2mm", "alice", "bracket-A", Priority.LOW);
        assertThatThrownBy(() -> hook.beforeTransition(cr, ChangeState.APPROVED))
                .isInstanceOf(TransitionValidationException.class);
    }

    @Test
    void approverMustNotBeTheRequester() {
        ChangeRequest cr = new ChangeRequest("bracket fix", "holes off by 2mm", "alice", "bracket-A", Priority.LOW);
        cr.setAssignee("alice");
        assertThatThrownBy(() -> hook.beforeTransition(cr, ChangeState.APPROVED))
                .isInstanceOf(TransitionValidationException.class);
    }

    @Test
    void approvalPassesWithADifferentAssignee() {
        ChangeRequest cr = new ChangeRequest("bracket fix", "holes off by 2mm", "alice", "bracket-A", Priority.LOW);
        cr.setAssignee("bob");
        assertThatCode(() -> hook.beforeTransition(cr, ChangeState.APPROVED))
                .doesNotThrowAnyException();
    }
}
