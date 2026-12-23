package com.meterwise.backend.dto.intake;

import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.QualityRequirement;
import com.meterwise.backend.enums.TaskType;

import java.math.BigDecimal;

/**
 * An editable extraction draft. It deliberately does not contain a database
 * model ID and is never sent to the cost engine in Milestone 1.
 */
public record WorkloadDraft(
    ModelProvider provider,
    String modelName,
    Long requestsPerMonth,
    Long averageInputTokens,
    Long averageOutputTokens,
    TaskType taskType,
    QualityRequirement qualityRequirement,
    BigDecimal repeatedPrefixSharePercent,
    BigDecimal batchEligibleSharePercent,
    FieldSource providerSource,
    FieldSource modelNameSource,
    FieldSource requestsPerMonthSource,
    FieldSource averageInputTokensSource,
    FieldSource averageOutputTokensSource,
    FieldSource taskTypeSource,
    FieldSource qualityRequirementSource,
    FieldSource repeatedPrefixSharePercentSource,
    FieldSource batchEligibleSharePercentSource
) {
}
