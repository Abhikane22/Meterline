package com.meterwise.backend.dto.response;

import com.meterwise.backend.enums.QualityRequirement;
import com.meterwise.backend.enums.TaskType;

import java.math.BigDecimal;
import java.util.List;

public record WorkloadCostResponse(
    Long currentModelId,
    String currentModelName,
    TaskType taskType,
    QualityRequirement qualityRequirement,
    Long requestsPerMonth,
    Long averageInputTokens,
    Long averageOutputTokens,
    BigDecimal monthlyInputCost,
    BigDecimal monthlyOutputCost,
    BigDecimal currentMonthlyCost,
    CostOptimizationResponse optimization,
    List<ModelCostOptionResponse> alternatives
) {
}