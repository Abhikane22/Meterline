package com.meterwise.backend.controller;

import com.meterwise.backend.dto.request.CostEstimateRequest;
import com.meterwise.backend.dto.response.CostEstimateResponse;
import com.meterwise.backend.service.CostEstimationService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class CostEstimationControllerTest {

    @Mock
    private CostEstimationService costEstimationService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator =
            new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = standaloneSetup(
            new CostEstimationController(costEstimationService)
        )
            .setValidator(validator)
            .build();
    }

    @Test
    void acceptsCompleteManualWorkloadWithoutAiIntake() throws Exception {
        CostEstimateResponse response = new CostEstimateResponse(
            0,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            List.of()
        );

        when(costEstimationService.estimate(any(CostEstimateRequest.class)))
            .thenReturn(response);

        mockMvc.perform(post("/api/v1/cost-estimates")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "workloads": [
                        {
                          "modelId": 1,
                          "requestsPerMonth": 100000,
                          "averageInputTokens": 2000,
                          "averageOutputTokens": 500,
                          "taskType": "CHAT",
                          "qualityRequirement": "CHEAPEST_THAT_WORKS",
                          "repeatedPrefixSharePercent": 0,
                          "batchEligibleSharePercent": 0,
                          "committedCapacitySharePercent": 0
                        }
                      ]
                    }
                    """))
            .andExpect(status().isOk());

        ArgumentCaptor<CostEstimateRequest> captor =
            ArgumentCaptor.forClass(CostEstimateRequest.class);

        verify(costEstimationService).estimate(captor.capture());

        assertEquals(
            1,
            captor.getValue().workloads().size()
        );

        assertEquals(
            100000L,
            captor.getValue().workloads().get(0).requestsPerMonth()
        );
    }

    @Test
    void rejectsManualWorkloadWithMissingRequiredMeasurements() throws Exception {
        mockMvc.perform(post("/api/v1/cost-estimates")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "workloads": [
                        {
                          "modelId": 1,
                          "requestsPerMonth": 100000,
                          "averageOutputTokens": 500,
                          "taskType": "CHAT",
                          "qualityRequirement": "CHEAPEST_THAT_WORKS",
                          "repeatedPrefixSharePercent": 0,
                          "batchEligibleSharePercent": 0,
                          "committedCapacitySharePercent": 0
                        }
                      ]
                    }
                    """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(costEstimationService);
    }
}