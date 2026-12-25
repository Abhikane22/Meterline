package com.meterwise.backend.service;
import com.meterwise.backend.service.WorkloadIntakeValidationException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.meterwise.backend.config.GeminiProperties;
import com.meterwise.backend.dto.intake.WorkloadIntakeResponse;
import com.meterwise.backend.service.impl.GeminiWorkloadInterpreter;
import com.meterwise.backend.service.impl.WorkloadDraftValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GeminiWorkloadInterpreterTest {

    @Mock
    private GeminiClient geminiClient;

    private ObjectMapper objectMapper;
    private GeminiProperties properties;
    private GeminiWorkloadInterpreter interpreter;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        properties = new GeminiProperties();
        properties.setEnabled(true);
        properties.setApiKey("test-key");
        interpreter = new GeminiWorkloadInterpreter(
            geminiClient, objectMapper, properties, new WorkloadDraftValidator()
        );
    }
    @Test
    void rejectsDescriptionAboveConfiguredLimitBeforeCallingGemini() {
        properties.setMaxInputCharacters(20);

        WorkloadIntakeValidationException exception = assertThrows(
            WorkloadIntakeValidationException.class,
            () -> interpreter.interpret(
                "This description is longer than twenty characters."
            )
        );

        assertTrue(exception.getMessage().contains("20 characters"));
        verifyNoInteractions(geminiClient);
    }

    @Test
    void rejectsBlankDescriptionBeforeCallingGemini() {
        assertThrows(
            WorkloadIntakeValidationException.class,
            () -> interpreter.interpret("   ")
        );

        verifyNoInteractions(geminiClient);
    }

    @Test
    void refusesToCallGeminiWhenApiKeyIsMissing() {
        properties.setApiKey(" ");

        assertThrows(
            WorkloadIntakeException.class,
            () -> interpreter.interpret("A support assistant workload")
        );

        verifyNoInteractions(geminiClient);
    }
    @Test
    void rejectsMalformedGeminiJson() {
        when(geminiClient.generateStructuredOutput(anyString()))
            .thenReturn("{ this is not valid JSON");

        assertThrows(
            WorkloadIntakeException.class,
            () -> interpreter.interpret("A support assistant workload")
        );
    }

    @Test
    void rejectsMoreWorkloadsThanConfiguredLimit() throws Exception {
        properties.setMaxWorkloads(1);

        when(geminiClient.generateStructuredOutput(anyString()))
            .thenReturn(json(2, false));

        assertThrows(
            WorkloadIntakeException.class,
            () -> interpreter.interpret("Two separate workloads")
        );
    }

    @Test
    void rejectsNumericValuesOutsideSupportedRange() throws Exception {
        String invalidJson = json(1, false).replace(
            "\"requestsPerMonth\":40000",
            "\"requestsPerMonth\":100000001"
        );

        when(geminiClient.generateStructuredOutput(anyString()))
            .thenReturn(invalidJson);

        assertThrows(
            WorkloadIntakeException.class,
            () -> interpreter.interpret("A support assistant workload")
        );
    }

    @Test
    void rejectsMissingFieldProvenance() throws Exception {
        String invalidJson = json(1, false).replace(
            "\"providerSource\":\"INFERRED\"",
            "\"providerSource\":null"
        );

        when(geminiClient.generateStructuredOutput(anyString()))
            .thenReturn(invalidJson);

        assertThrows(
            WorkloadIntakeException.class,
            () -> interpreter.interpret("A support assistant workload")
        );
    }
    @Test
    void extractsOneWorkloadAndPreservesFieldProvenance() throws Exception {
        when(geminiClient.generateStructuredOutput(anyString())).thenReturn(json(1, false));

        WorkloadIntakeResponse response = interpreter.interpret(
            "We use GPT-4.1 for 40k support chats per month."
        );

        assertEquals(1, response.workloads().size());
        assertEquals(40000L, response.workloads().get(0).requestsPerMonth());
        assertEquals("EXPLICIT", response.workloads().get(0).requestsPerMonthSource().name());
        assertEquals("INFERRED", response.workloads().get(0).providerSource().name());
        assertTrue(response.reviewRequired());
    }

    @Test
    void supportsMultipleDistinctWorkloads() throws Exception {
        when(geminiClient.generateStructuredOutput(anyString())).thenReturn(json(2, false));

        WorkloadIntakeResponse response = interpreter.interpret(
            "GPT-4.1 handles support chats; Mistral handles nightly ticket tagging."
        );

        assertEquals(2, response.workloads().size());
        assertEquals("GPT-4.1", response.workloads().get(0).modelName());
        assertEquals("Mistral Large", response.workloads().get(1).modelName());
    }

    @Test
    void leavesUnknownMeasurementsNullAndMarkedMissing() throws Exception {
        when(geminiClient.generateStructuredOutput(anyString())).thenReturn(json(1, false));

        WorkloadIntakeResponse response = interpreter.interpret("We use GPT-4.1 for 40k chats.");
        var workload = response.workloads().get(0);

        assertNull(workload.averageInputTokens());
        assertEquals("MISSING", workload.averageInputTokensSource().name());
        assertNull(workload.repeatedPrefixSharePercent());
        assertEquals("MISSING", workload.repeatedPrefixSharePercentSource().name());
    }

    @Test
    void rejectsAValueMarkedAsMissing() throws Exception {
        when(geminiClient.generateStructuredOutput(anyString())).thenReturn(json(1, true));

        assertThrows(WorkloadIntakeException.class,
            () -> interpreter.interpret("We use GPT-4.1 for 40k chats."));
    }

    @Test
    void mapsProviderFailureToSafeIntakeException() {
        when(geminiClient.generateStructuredOutput(anyString()))
            .thenThrow(new IllegalStateException("provider detail must not reach the user"));

        WorkloadIntakeException exception = assertThrows(
            WorkloadIntakeException.class,
            () -> interpreter.interpret("A support assistant workload")
        );
        assertTrue(exception.getMessage().contains("temporarily unavailable"));
        assertFalse(exception.getMessage().contains("provider detail"));
    }

    @Test
    void refusesToCallGeminiWhenFeatureIsDisabled() {
        properties.setEnabled(false);

        assertThrows(WorkloadIntakeException.class,
            () -> interpreter.interpret("A support assistant workload"));
        verifyNoInteractions(geminiClient);
    }

    private String json(int workloadCount, boolean invalidProvenance) throws Exception {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("summary", "Two workloads were identified.");
        ArrayNode workloads = root.putArray("workloads");
        for (int index = 0; index < workloadCount; index++) {
            ObjectNode line = workloads.addObject();
            line.put("provider", index == 0 ? "OPENAI" : "MISTRAL");
            line.put("modelName", index == 0 ? "GPT-4.1" : "Mistral Large");
            line.put("requestsPerMonth", 40000);
            line.putNull("averageInputTokens");
            line.putNull("averageOutputTokens");
            line.put("taskType", index == 0 ? "CHAT" : "CLASSIFICATION_EXTRACTION");
            line.putNull("qualityRequirement");
            line.putNull("repeatedPrefixSharePercent");
            line.putNull("batchEligibleSharePercent");
            line.put("providerSource", "INFERRED");
            line.put("modelNameSource", "EXPLICIT");
            line.put("requestsPerMonthSource", invalidProvenance ? "MISSING" : "EXPLICIT");
            line.put("averageInputTokensSource", "MISSING");
            line.put("averageOutputTokensSource", "MISSING");
            line.put("taskTypeSource", "INFERRED");
            line.put("qualityRequirementSource", "MISSING");
            line.put("repeatedPrefixSharePercentSource", "MISSING");
            line.put("batchEligibleSharePercentSource", "MISSING");
        }
        return objectMapper.writeValueAsString(root);
    }
}
