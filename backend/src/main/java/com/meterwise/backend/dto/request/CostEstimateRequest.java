package com.meterwise.backend.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CostEstimateRequest(

    @NotEmpty(message = "At least one workload line is required")
    @Size(max = 50, message = "Maximum 50 workload lines are allowed")
    List<@Valid WorkloadLineRequest> workloads

) {
}