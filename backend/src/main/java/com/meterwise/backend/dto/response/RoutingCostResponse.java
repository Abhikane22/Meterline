package com.meterwise.backend.dto.response;

import java.math.BigDecimal;

public record RoutingCostResponse(

    Long modelId,

    String modelName,

    BigDecimal trafficSharePercent,

    BigDecimal monthlyCost

) {
}