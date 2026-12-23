package com.meterwise.backend.service;

import com.meterwise.backend.dto.intake.WorkloadIntakeResponse;

public interface WorkloadInterpreter {
    WorkloadIntakeResponse interpret(String description);
}
