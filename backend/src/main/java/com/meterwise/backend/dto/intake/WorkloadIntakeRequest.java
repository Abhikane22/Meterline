package com.meterwise.backend.dto.intake;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record WorkloadIntakeRequest(
    @NotBlank(message = "Describe at least one LLM workload")
    @Size(max = 4000, message = "Description must be 4,000 characters or fewer")
    String description
) {
}
