package com.meterwise.backend.dto.response;

import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.ModelQualityTier;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ModelResponse(
    Long id,
    ModelProvider provider,
    String providerModelId,
    String displayName,
    BigDecimal inputPricePerMillion,
    BigDecimal outputPricePerMillion,
    ModelQualityTier qualityTier,
    boolean supportsPromptCaching,
    boolean supportsBatch,
    String pricingSourceUrl,
    LocalDate pricingCheckedAt
) {

    public static ModelResponse from(Model model) {
        return new ModelResponse(
            model.getId(),
            model.getProvider(),
            model.getProviderModelId(),
            model.getDisplayName(),
            model.getInputPricePerMillion(),
            model.getOutputPricePerMillion(),
            model.getQualityTier(),
            model.isSupportsPromptCaching(),
            model.isSupportsBatch(),
            model.getPricingSourceUrl(),
            model.getPricingCheckedAt()
        );
    }
}