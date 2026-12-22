package com.meterwise.backend.controller;

import com.meterwise.backend.dto.request.CostEstimateRequest;
import com.meterwise.backend.dto.response.CostEstimateResponse;
import com.meterwise.backend.service.CostEstimationService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/cost-estimates")
public class CostEstimationController {

    private final CostEstimationService costEstimationService;

    public CostEstimationController(
        CostEstimationService costEstimationService
    ) {
        this.costEstimationService = costEstimationService;
    }

    @PostMapping
    public CostEstimateResponse estimate(
        @Valid @RequestBody CostEstimateRequest request
    ) {
        return costEstimationService.estimate(request);
    }
}