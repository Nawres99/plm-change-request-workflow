package com.nawres.plm.web.dto;

import com.nawres.plm.domain.ChangeState;
import jakarta.validation.constraints.NotNull;

public class TransitionRequest {

    @NotNull
    private ChangeState targetState;

    public ChangeState getTargetState() {
        return targetState;
    }

    public void setTargetState(ChangeState targetState) {
        this.targetState = targetState;
    }
}
