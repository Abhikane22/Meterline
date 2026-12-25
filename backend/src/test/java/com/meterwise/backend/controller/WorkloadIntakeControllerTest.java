package com.meterwise.backend.controller;

import com.meterwise.backend.service.WorkloadInterpreter;
import com.meterwise.backend.service.WorkloadIntakeException;
import com.meterwise.backend.service.WorkloadIntakeValidationException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class WorkloadIntakeControllerTest {

    @Mock
    private WorkloadInterpreter workloadInterpreter;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator =
            new LocalValidatorFactoryBean();

        validator.afterPropertiesSet();

        mockMvc = standaloneSetup(
            new WorkloadIntakeController(workloadInterpreter)
        )
            .setValidator(validator)
            .build();
    }

    @Test
    void rejectsBlankDescriptionWithBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/workload-intake/interpret")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "description": " "
                    }
                    """))
            .andExpect(status().isBadRequest());

        verifyNoInteractions(workloadInterpreter);
    }

    @Test
    void mapsConfiguredInputLimitFailureToBadRequest() throws Exception {
        when(workloadInterpreter.interpret("A workload description"))
            .thenThrow(new WorkloadIntakeValidationException(
                "Description exceeds the configured limit."
            ));

        mockMvc.perform(post("/api/v1/workload-intake/interpret")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "description": "A workload description"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code")
                .value("INVALID_WORKLOAD_DESCRIPTION"));

        verify(workloadInterpreter).interpret("A workload description");
    }

    @Test
    void mapsAiFailureToServiceUnavailable() throws Exception {
        when(workloadInterpreter.interpret("A workload description"))
            .thenThrow(new WorkloadIntakeException("Internal provider detail"));

        mockMvc.perform(post("/api/v1/workload-intake/interpret")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "description": "A workload description"
                    }
                    """))
            .andExpect(status().isServiceUnavailable())
            .andExpect(jsonPath("$.code").value("AI_INTAKE_UNAVAILABLE"))
            .andExpect(jsonPath("$.message")
                .value("AI interpretation is temporarily unavailable. Continue with manual entry."));

        verify(workloadInterpreter).interpret("A workload description");
    }
}