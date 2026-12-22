package com.meterwise.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CostEstimateResponse(
    int workloadCount,
    BigDecimal totalCurrentMonthlyCost,
    BigDecimal totalOptimizedMonthlyCost,
    BigDecimal totalMonthlySavings,
    BigDecimal totalSavingsPercentage,
    BigDecimal totalAnnualCost,
    BigDecimal totalAnnualSavings,
    List<WorkloadCostResponse> workloads
) {
}