package com.meterwise.backend.service;

import com.meterwise.backend.dto.request.CostEstimateRequest;
import com.meterwise.backend.dto.response.CostEstimateResponse;

public interface CostEstimationService {

    CostEstimateResponse estimate(CostEstimateRequest request);
}