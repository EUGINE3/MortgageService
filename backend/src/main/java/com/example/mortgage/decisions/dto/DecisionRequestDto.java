package com.example.mortgage.decisions.dto;

import com.example.mortgage.shared.common.enums.DecisionType;
import jakarta.validation.constraints.NotNull;

public class DecisionRequestDto {

    @NotNull(message = "Decision is required")
    public DecisionType decision;

    public String comments;

    // Constructors
    public DecisionRequestDto() {
    }

    public DecisionRequestDto(DecisionType decision, String comments) {
        this.decision = decision;
        this.comments = comments;
    }
}
