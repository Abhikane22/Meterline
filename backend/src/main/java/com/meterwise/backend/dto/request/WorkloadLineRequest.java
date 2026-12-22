package com.meterwise.backend.dto.request;

import com.meterwise.backend.enums.QualityRequirement;
import com.meterwise.backend.enums.TaskType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public record WorkloadLineRequest(

    @NotNull(message = "Model ID is required")
    Long modelId,

    @NotNull(message = "Monthly request count is required")
    @Min(1)
    @Max(100000000)
    Long requestsPerMonth,

    @NotNull(message = "Average input tokens are required")
    @Min(0)
    @Max(10000000)
    Long averageInputTokens,

    @NotNull(message = "Average output tokens are required")
    @Min(0)
    @Max(10000000)
    Long averageOutputTokens,

    @NotNull(message = "Task type is required")
    TaskType taskType,

    @NotNull(message = "Quality requirement is required")
    QualityRequirement qualityRequirement,

    @NotNull(message = "Repeated prefix share is required")
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    BigDecimal repeatedPrefixSharePercent,

    @NotNull(message = "Batch eligible share is required")
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    BigDecimal batchEligibleSharePercent,

    @Valid
    @Size(max = 10, message = "A maximum of 10 routing models is allowed")
    List<ModelRoutingRequest> routing,

    @NotNull(message = "Committed capacity share is required")
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    BigDecimal committedCapacitySharePercent

) {

    public WorkloadLineRequest {

        if (committedCapacitySharePercent == null) {
            committedCapacitySharePercent = BigDecimal.ZERO;
        }
    }

    // Original constructor: no routing, no committed capacity.
    public WorkloadLineRequest(
        Long modelId,
        Long requestsPerMonth,
        Long averageInputTokens,
        Long averageOutputTokens,
        TaskType taskType,
        QualityRequirement qualityRequirement,
        BigDecimal repeatedPrefixSharePercent,
        BigDecimal batchEligibleSharePercent
    ) {
        this(
            modelId,
            requestsPerMonth,
            averageInputTokens,
            averageOutputTokens,
            taskType,
            qualityRequirement,
            repeatedPrefixSharePercent,
            batchEligibleSharePercent,
            null,
            BigDecimal.ZERO
        );
    }

    // Constructor with routing but no committed capacity.
    public WorkloadLineRequest(
        Long modelId,
        Long requestsPerMonth,
        Long averageInputTokens,
        Long averageOutputTokens,
        TaskType taskType,
        QualityRequirement qualityRequirement,
        BigDecimal repeatedPrefixSharePercent,
        BigDecimal batchEligibleSharePercent,
        List<ModelRoutingRequest> routing
    ) {
        this(
            modelId,
            requestsPerMonth,
            averageInputTokens,
            averageOutputTokens,
            taskType,
            qualityRequirement,
            repeatedPrefixSharePercent,
            batchEligibleSharePercent,
            routing,
            BigDecimal.ZERO
        );
    }
}