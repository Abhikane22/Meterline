package com.meterwise.backend.dto.request;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ModelRoutingRequest(

    @NotNull(message = "Routing model ID is required")
    Long modelId,

    @NotNull(message = "Traffic share is required")
    @DecimalMin("0.01")
    @DecimalMax("100.0")
    BigDecimal trafficSharePercent

) {
}