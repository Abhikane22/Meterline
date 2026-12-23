package com.meterwise.backend.dto.intake;

public record WorkloadIntakeErrorResponse(
    String code,
    String message
) {
}
