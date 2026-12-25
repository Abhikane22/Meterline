package com.meterwise.backend.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.meterwise.backend.config.GeminiProperties;
import com.meterwise.backend.service.WorkloadIntakeException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.net.SocketTimeoutException;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.*;

class GeminiApiClientTest {

    private static final String BASE_URL =
        "https://generativelanguage.googleapis.com";

    private static final String ENDPOINT =
        BASE_URL + "/v1beta/interactions";

    private GeminiProperties properties;
    private MockRestServiceServer server;
    private GeminiApiClient client;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        properties = new GeminiProperties();
        properties.setEnabled(true);
        properties.setApiKey("test-key");
        properties.setModel("primary-model");
        properties.setFallbackModel("fallback-model");

        objectMapper = new ObjectMapper();

        RestClient.Builder builder = RestClient.builder()
            .baseUrl(BASE_URL);

        server = MockRestServiceServer.bindTo(builder).build();

        client = new GeminiApiClient(
            builder.build(),
            properties,
            objectMapper
        );
    }

    @Test
    void extractsStructuredTextFromSuccessfulResponse() throws Exception {
        server.expect(requestTo(ENDPOINT))
            .andExpect(method(HttpMethod.POST))
            .andExpect(header("x-goog-api-key", "test-key"))
            .andExpect(content().contentTypeCompatibleWith(
                MediaType.APPLICATION_JSON
            ))
            .andRespond(withSuccess(
                apiResponse("{\"summary\":\"ok\"}"),
                MediaType.APPLICATION_JSON
            ));

        String result = client.generateStructuredOutput("Test workload");

        assertEquals("{\"summary\":\"ok\"}", result);
        server.verify();
    }

    @Test
    void retriesPrimaryModelAndUsesFallbackAfterRateLimit() throws Exception {
        server.expect(requestTo(ENDPOINT))
            .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        server.expect(requestTo(ENDPOINT))
            .andRespond(withStatus(HttpStatus.TOO_MANY_REQUESTS));

        server.expect(requestTo(ENDPOINT))
            .andRespond(withSuccess(
                apiResponse("{\"summary\":\"fallback worked\"}"),
                MediaType.APPLICATION_JSON
            ));

        String result = client.generateStructuredOutput("Test workload");

        assertEquals("{\"summary\":\"fallback worked\"}", result);
        server.verify();
    }

    @Test
    void doesNotRetryNonRetryableBadRequest() {
        server.expect(requestTo(ENDPOINT))
            .andRespond(
                withStatus(HttpStatus.BAD_REQUEST).body("Invalid request")
            );

        assertThrows(
            WorkloadIntakeException.class,
            () -> client.generateStructuredOutput("Test workload")
        );

        server.verify();
    }

    @Test
    void retriesAfterTimeoutAndFailsSafelyWhenAllAttemptsAreExhausted() {
        properties.setFallbackModel("");

        server.expect(requestTo(ENDPOINT))
            .andRespond(withException(
                new SocketTimeoutException("simulated timeout")
            ));

        server.expect(requestTo(ENDPOINT))
            .andRespond(withException(
                new SocketTimeoutException("simulated timeout")
            ));

        WorkloadIntakeException exception = assertThrows(
            WorkloadIntakeException.class,
            () -> client.generateStructuredOutput("Test workload")
        );

        assertTrue(exception.getMessage().contains("temporarily unavailable"));
        server.verify();
    }

    @Test
    void doesNotCallProviderWhenFeatureIsDisabled() {
        properties.setEnabled(false);

        assertThrows(
            WorkloadIntakeException.class,
            () -> client.generateStructuredOutput("Test workload")
        );

        server.verify();
    }

    @Test
    void doesNotCallProviderWhenApiKeyIsMissing() {
        properties.setApiKey(" ");

        assertThrows(
            WorkloadIntakeException.class,
            () -> client.generateStructuredOutput("Test workload")
        );

        server.verify();
    }

    private String apiResponse(String generatedText) throws Exception {
        String escapedText = objectMapper.writeValueAsString(generatedText);

        return """
            {
              "status": "completed",
              "steps": [
                {
                  "type": "model_output",
                  "content": [
                    {
                      "type": "text",
                      "text": %s
                    }
                  ]
                }
              ]
            }
            """.formatted(escapedText);
    }
}