package com.meterwise.backend.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
@ConfigurationProperties(prefix = "meterline.gemini")
public class GeminiProperties {

    private boolean enabled = false;
    private String apiKey = "";
    private String model = "gemini-3.5-flash-lite";
    private String fallbackModel = "gemini-3.8-flash";
    private int maxInputCharacters = 4000;
    private int maxWorkloads = 10;
    private Duration connectTimeout = Duration.ofSeconds(3);
    private Duration readTimeout = Duration.ofSeconds(25);

    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public String getApiKey() { return apiKey; }
    public void setApiKey(String apiKey) { this.apiKey = apiKey; }
    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }
    public int getMaxInputCharacters() { return maxInputCharacters; }
    public void setMaxInputCharacters(int maxInputCharacters) { this.maxInputCharacters = maxInputCharacters; }
    public int getMaxWorkloads() { return maxWorkloads; }
    public void setMaxWorkloads(int maxWorkloads) { this.maxWorkloads = maxWorkloads; }
    public Duration getConnectTimeout() { return connectTimeout; }
    public void setConnectTimeout(Duration connectTimeout) { this.connectTimeout = connectTimeout; }
    public Duration getReadTimeout() { return readTimeout; }
    public void setReadTimeout(Duration readTimeout) { this.readTimeout = readTimeout; }
    public String getFallbackModel() {
        return fallbackModel;
    }

    public void setFallbackModel(String fallbackModel) {
        this.fallbackModel = fallbackModel;
    }
    public boolean isConfigured() {
        return enabled && apiKey != null && !apiKey.isBlank();
    }
}
