package com.meterwise.backend.service;

public interface TransactionalEmailService {
    DeliveryResult sendSavedReport(String recipient, String reportUrl, String idempotencyKey);
    record DeliveryResult(boolean accepted, String providerMessage) {}
}
