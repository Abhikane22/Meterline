package com.meterwise.backend.service.impl;

import com.meterwise.backend.dto.intake.FieldSource;
import com.meterwise.backend.dto.intake.WorkloadDraft;
import com.meterwise.backend.dto.intake.WorkloadIntakeResponse;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class WorkloadDraftValidator {

    private static final long MAX_REQUESTS_PER_MONTH = 100_000_000L;
    private static final long MAX_TOKENS_PER_REQUEST = 10_000_000L;
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final BigDecimal HUNDRED = new BigDecimal("100");

    public void validate(WorkloadIntakeResponse response, int maxWorkloads) {
        if (response == null || response.summary() == null || response.summary().isBlank()) {
            throw new IllegalArgumentException("A non-empty summary is required.");
        }
        if (response.workloads() == null || response.workloads().isEmpty()
                || response.workloads().size() > maxWorkloads) {
            throw new IllegalArgumentException("The response must contain between 1 and "
                + maxWorkloads + " workload lines.");
        }

        for (WorkloadDraft draft : response.workloads()) {
            if (draft == null) throw new IllegalArgumentException("Workload line cannot be null.");

            validatePair(draft.provider(), draft.providerSource(), "provider");
            validatePair(draft.modelName(), draft.modelNameSource(), "modelName");
            validatePair(draft.requestsPerMonth(), draft.requestsPerMonthSource(), "requestsPerMonth");
            validatePair(draft.averageInputTokens(), draft.averageInputTokensSource(), "averageInputTokens");
            validatePair(draft.averageOutputTokens(), draft.averageOutputTokensSource(), "averageOutputTokens");
            validatePair(draft.taskType(), draft.taskTypeSource(), "taskType");
            validatePair(draft.qualityRequirement(), draft.qualityRequirementSource(), "qualityRequirement");
            validatePair(draft.repeatedPrefixSharePercent(), draft.repeatedPrefixSharePercentSource(), "repeatedPrefixSharePercent");
            validatePair(draft.batchEligibleSharePercent(), draft.batchEligibleSharePercentSource(), "batchEligibleSharePercent");

            if (draft.modelName() != null && (draft.modelName().isBlank() || draft.modelName().length() > 150)) {
                throw new IllegalArgumentException("Model name must contain 1 to 150 characters.");
            }
            validateLong(draft.requestsPerMonth(), 1, MAX_REQUESTS_PER_MONTH, "requestsPerMonth");
            validateLong(draft.averageInputTokens(), 0, MAX_TOKENS_PER_REQUEST, "averageInputTokens");
            validateLong(draft.averageOutputTokens(), 0, MAX_TOKENS_PER_REQUEST, "averageOutputTokens");
            validatePercent(draft.repeatedPrefixSharePercent(), "repeatedPrefixSharePercent");
            validatePercent(draft.batchEligibleSharePercent(), "batchEligibleSharePercent");
        }
    }

    private void validateLong(Long value, long minimum, long maximum, String field) {
        if (value != null && (value < minimum || value > maximum)) {
            throw new IllegalArgumentException(field + " is outside the supported range.");
        }
    }

    private void validatePercent(BigDecimal value, String field) {
        if (value != null && (value.compareTo(ZERO) < 0 || value.compareTo(HUNDRED) > 0)) {
            throw new IllegalArgumentException(field + " must be between 0 and 100.");
        }
    }

    private void validatePair(Object value, FieldSource source, String field) {
        if (source == null) {
            throw new IllegalArgumentException(field + " provenance is required.");
        }
        if (value == null && source != FieldSource.MISSING) {
            throw new IllegalArgumentException(field + " must be marked MISSING when its value is null.");
        }
        if (value != null && source == FieldSource.MISSING) {
            throw new IllegalArgumentException(field + " cannot have a value and be marked MISSING.");
        }
    }
}
