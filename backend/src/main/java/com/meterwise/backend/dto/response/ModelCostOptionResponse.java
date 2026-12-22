package com.meterwise.backend.dto.response;

import com.meterwise.backend.enums.ModelQualityTier;
import com.meterwise.backend.enums.ModelProvider;

import java.math.BigDecimal;

public record ModelCostOptionResponse(
    Long modelId,
    ModelProvider provider,
    String providerModelId,
    String displayName,
    ModelQualityTier qualityTier,
    BigDecimal monthlyCost,
    BigDecimal monthlySavings,
    BigDecimal savingsPercentage
) {
}