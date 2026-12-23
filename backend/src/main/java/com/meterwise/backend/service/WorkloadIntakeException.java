package com.meterwise.backend.service;

public class WorkloadIntakeException extends RuntimeException {
    public WorkloadIntakeException(String message) {
        super(message);
    }

    public WorkloadIntakeException(String message, Throwable cause) {
        super(message, cause);
    }
}
