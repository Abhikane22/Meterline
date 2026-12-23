package com.meterwise.backend.dto.intake;

import java.util.List;

public record WorkloadIntakeResponse(
    String summary,
    List<WorkloadDraft> workloads,
    boolean reviewRequired
) {
}
