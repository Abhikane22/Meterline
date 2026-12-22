package com.meterwise.backend.dto.response;

import java.math.BigDecimal;
import java.util.List;

public record CostOptimizationResponse(

    BigDecimal baselineMonthlyCost,

    BigDecimal routedMonthlyCost,

    BigDecimal routingSavings,

    BigDecimal cachingSavings,

    BigDecimal batchSavings,

    BigDecimal committedCapacitySavings,

    BigDecimal optimizedMonthlyCost,

    BigDecimal totalSavings,

    BigDecimal savingsPercentage,

    boolean routingApplied,

    boolean cachingApplied,

    boolean batchApplied,

    boolean committedCapacityApplied,

    List<RoutingCostResponse> routingBreakdown

) {
}