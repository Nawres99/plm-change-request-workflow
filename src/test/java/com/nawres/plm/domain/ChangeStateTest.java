package com.nawres.plm.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class ChangeStateTest {

    @Test
    void draftCanGoToReviewOrCancelled() {
        assertThat(ChangeState.DRAFT.canTransitionTo(ChangeState.IN_REVIEW)).isTrue();
        assertThat(ChangeState.DRAFT.canTransitionTo(ChangeState.CANCELLED)).isTrue();
        assertThat(ChangeState.DRAFT.canTransitionTo(ChangeState.APPROVED)).isFalse();
        assertThat(ChangeState.DRAFT.canTransitionTo(ChangeState.RELEASED)).isFalse();
    }

    @Test
    void inReviewCanBeApprovedRejectedOrCancelled() {
        assertThat(ChangeState.IN_REVIEW.allowedTargets())
                .containsExactlyInAnyOrder(ChangeState.APPROVED, ChangeState.REJECTED, ChangeState.CANCELLED);
    }

    @Test
    void approvedOnlyReleases() {
        assertThat(ChangeState.APPROVED.allowedTargets()).containsExactly(ChangeState.RELEASED);
    }

    @Test
    void endStatesGoNowhere() {
        assertThat(ChangeState.RELEASED.allowedTargets()).isEmpty();
        assertThat(ChangeState.REJECTED.allowedTargets()).isEmpty();
        assertThat(ChangeState.CANCELLED.allowedTargets()).isEmpty();
    }
}
