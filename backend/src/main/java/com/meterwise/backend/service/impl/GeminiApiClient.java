package com.meterwise.backend.service.impl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;
import com.fasterxml.jackson.databind.JsonNode;
import com.meterwise.backend.config.GeminiProperties;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.QualityRequirement;
import com.meterwise.backend.enums.TaskType;
import com.meterwise.backend.dto.intake.FieldSource;
import com.meterwise.backend.service.GeminiClient;
import com.meterwise.backend.service.WorkloadIntakeException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Component
public class GeminiApiClient implements GeminiClient {

    private final RestClient restClient;
    private final GeminiProperties properties;
    
    
    private final ObjectMapper objectMapper;
    private static final Logger log =
    LoggerFactory.getLogger(GeminiApiClient.class);
    

    private static final int MAX_ATTEMPTS_PER_MODEL = 2;
    private static final long RETRY_DELAY_MS = 500L;
    public GeminiApiClient(
        @Qualifier("geminiRestClient") RestClient restClient,
        GeminiProperties properties,
        ObjectMapper objectMapper
    ) {
        this.restClient = restClient;
        this.properties = properties;
        this.objectMapper = objectMapper;
    }

    
        
    @Override
    public String generateStructuredOutput(String prompt) {
        if (!properties.isConfigured()) {
            throw new WorkloadIntakeException("Gemini intake is not configured.");
        }

        List<String> models = new ArrayList<>();

        if (properties.getModel() != null && !properties.getModel().isBlank()) {
            models.add(properties.getModel().trim());
        }

        if (properties.getFallbackModel() != null
                && !properties.getFallbackModel().isBlank()
                && !models.contains(properties.getFallbackModel().trim())) {
            models.add(properties.getFallbackModel().trim());
        }

        RuntimeException lastFailure = null;

        for (String model : models) {
            for (int attempt = 1; attempt <= MAX_ATTEMPTS_PER_MODEL; attempt++) {
                try {
                    log.info(
                        "Attempting Gemini workload interpretation using model {} (attempt {}/{})",
                        model,
                        attempt,
                        MAX_ATTEMPTS_PER_MODEL
                    );

                    return callModel(prompt, model);

                } catch (RestClientResponseException exception) {
                    int status = exception.getStatusCode().value();

                    if (!isRetryableStatus(status)) {
                        log.error(
                            "Gemini model {} rejected the request with HTTP {}: {}",
                            model,
                            status,
                            truncate(exception.getResponseBodyAsString(), 1000)
                        );

                        throw new WorkloadIntakeException(
                            "Gemini rejected the workload interpretation request.",
                            exception
                        );
                    }

                    lastFailure = exception;

                    log.warn(
                        "Gemini model {} returned HTTP {} on attempt {}/{}. {}",
                        model,
                        status,
                        attempt,
                        MAX_ATTEMPTS_PER_MODEL,
                        attempt < MAX_ATTEMPTS_PER_MODEL
                            ? "Retrying after a short delay."
                            : "Moving to the next configured model."
                    );

                } catch (ResourceAccessException exception) {
                    lastFailure = exception;

                    log.warn(
                        "Network or timeout failure for Gemini model {} on attempt {}/{}. {}",
                        model,
                        attempt,
                        MAX_ATTEMPTS_PER_MODEL,
                        attempt < MAX_ATTEMPTS_PER_MODEL
                            ? "Retrying after a short delay."
                            : "Moving to the next configured model."
                    );
                }catch (WorkloadIntakeException exception) {
                    throw exception;

                } catch (RuntimeException exception) {
                    log.error(
                        "Unexpected Gemini client failure for model {}.",
                        model,
                        exception
                    );

                    throw new WorkloadIntakeException(
                        "Gemini could not interpret the workload description.",
                        exception
                    );
                }

                if (attempt < MAX_ATTEMPTS_PER_MODEL) {
                    waitBeforeRetry(model);
                }
            }
        }

        log.error(
            "All configured Gemini models failed. Manual workload entry should be used.",
            lastFailure
        );

        throw new WorkloadIntakeException(
            "Gemini is temporarily unavailable across the configured models.",
            lastFailure
        );
    }

private String callModel(String prompt, String model) {
    Map<String, Object> requestBody = new LinkedHashMap<>();

    requestBody.put("model", model);
    requestBody.put("input", List.of(
        Map.of(
            "type", "user_input",
            "content", List.of(
                Map.of(
                    "type", "text",
                    "text", prompt
                )
            )
        )
    ));
    requestBody.put("store", false);

    requestBody.put("response_format", List.of(
        Map.of(
            "type", "text",
            "mime_type", "application/json",
            "schema", responseSchema()
        )
    ));

    String responseBody = restClient.post()
        .uri("/v1beta/interactions")
        .header("x-goog-api-key", properties.getApiKey())
        .contentType(MediaType.APPLICATION_JSON)
        .body(requestBody)
        .retrieve()
        .body(String.class);

    if (responseBody == null || responseBody.isBlank()) {
        throw new WorkloadIntakeException(
            "Gemini returned an empty response."
        );
    }

    try {
        JsonNode response = objectMapper.readTree(responseBody);
        return extractOutputText(response);
    } catch (JsonProcessingException exception) {
        throw new WorkloadIntakeException(
            "Gemini returned an invalid JSON response.",
            exception
        );
    }
}
private boolean isRetryableStatus(int status) {
    return status == 408
        || status == 429
        || status >= 500;
}

private void waitBeforeRetry(String model) {
    try {
        Thread.sleep(RETRY_DELAY_MS);
    } catch (InterruptedException exception) {
        Thread.currentThread().interrupt();

        throw new WorkloadIntakeException(
            "Gemini retry was interrupted.",
            exception
        );
    }
}

private String truncate(String value, int maxLength) {
    if (value == null || value.length() <= maxLength) {
        return value;
    }

    return value.substring(0, maxLength) + "...";
}

    private String extractOutputText(JsonNode response) {
        if (response == null || !"completed".equals(response.path("status").asText())) {
            throw new WorkloadIntakeException("Gemini returned an incomplete response.");
        }

        JsonNode steps = response.path("steps");
        for (JsonNode step : steps) {
            if (!"model_output".equals(step.path("type").asText())) {
                continue;
            }
            for (JsonNode part : step.path("content")) {
                if ("text".equals(part.path("type").asText())) {
                    String text = part.path("text").asText("");
                    if (!text.isBlank()) {
                        return text;
                    }
                }
            }
        }

        throw new WorkloadIntakeException("Gemini returned no structured text output.");
    }

    private Map<String, Object> responseSchema() {
        Map<String, Object> fields = new LinkedHashMap<>();
        addEnumField(fields, "provider", ModelProvider.class, true,
            "Provider that currently serves this workload.");
        addStringField(fields, "modelName", true,
            "Exact current model name or model family stated by the user.");
        addIntegerField(fields, "requestsPerMonth", true,
            "Number of requests per month. Convert k and million shorthand to integers.");
        addIntegerField(fields, "averageInputTokens", true,
            "Average input tokens per request. Do not estimate if absent.");
        addIntegerField(fields, "averageOutputTokens", true,
            "Average output tokens per request. Do not estimate if absent.");
        addEnumField(fields, "taskType", TaskType.class, true,
            "Task performed by this workload.");
        addEnumField(fields, "qualityRequirement", QualityRequirement.class, true,
            "Required quality/cost trade-off, only when stated or clearly implied.");
        addNumberField(fields, "repeatedPrefixSharePercent", true,
            "Percentage of input tokens that repeat across requests, from 0 to 100.");
        addNumberField(fields, "batchEligibleSharePercent", true,
            "Percentage of requests that can wait up to 24 hours, from 0 to 100.");

        addEnumField(fields, "providerSource", FieldSource.class, false, "How provider was obtained.");
        addEnumField(fields, "modelNameSource", FieldSource.class, false, "How model name was obtained.");
        addEnumField(fields, "requestsPerMonthSource", FieldSource.class, false, "How request volume was obtained.");
        addEnumField(fields, "averageInputTokensSource", FieldSource.class, false, "How input tokens were obtained.");
        addEnumField(fields, "averageOutputTokensSource", FieldSource.class, false, "How output tokens were obtained.");
        addEnumField(fields, "taskTypeSource", FieldSource.class, false, "How task type was obtained.");
        addEnumField(fields, "qualityRequirementSource", FieldSource.class, false, "How quality requirement was obtained.");
        addEnumField(fields, "repeatedPrefixSharePercentSource", FieldSource.class, false, "How repeated-prefix share was obtained.");
        addEnumField(fields, "batchEligibleSharePercentSource", FieldSource.class, false, "How batch share was obtained.");

        Map<String, Object> workloadSchema = new LinkedHashMap<>();
        workloadSchema.put("type", "object");
        workloadSchema.put("properties", fields);
        workloadSchema.put("required", new ArrayList<>(fields.keySet()));

        Map<String, Object> workloadsField = new LinkedHashMap<>();
        workloadsField.put("type", "array");
        workloadsField.put("items", workloadSchema);

        Map<String, Object> rootProperties = new LinkedHashMap<>();
        rootProperties.put("summary", Map.of("type", "string"));
        rootProperties.put("workloads", workloadsField);

        Map<String, Object> root = new LinkedHashMap<>();
        root.put("type", "object");
        root.put("properties", rootProperties);
        root.put("required", List.of("summary", "workloads"));
        return root;
    }

    private void addStringField(Map<String, Object> fields, String name,
                                boolean nullable, String description) {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "string");
        schema.put("description", description);
        if (nullable) schema.put("nullable", true);
        fields.put(name, schema);
    }

    private void addIntegerField(Map<String, Object> fields, String name,
                                 boolean nullable, String description) {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "integer");
        schema.put("description", description);
        if (nullable) schema.put("nullable", true);
        fields.put(name, schema);
    }

    private void addNumberField(Map<String, Object> fields, String name,
                                boolean nullable, String description) {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "number");
        schema.put("description", description);
        if (nullable) schema.put("nullable", true);
        fields.put(name, schema);
    }

    private <E extends Enum<E>> void addEnumField(
        Map<String, Object> fields,
        String name,
        Class<E> enumType,
        boolean nullable,
        String description
    ) {
        Map<String, Object> schema = new LinkedHashMap<>();
        schema.put("type", "string");
        schema.put("enum", java.util.Arrays.stream(enumType.getEnumConstants())
            .map(Enum::name).toList());
        schema.put("description", description);
        if (nullable) schema.put("nullable", true);
        fields.put(name, schema);
    }
}
