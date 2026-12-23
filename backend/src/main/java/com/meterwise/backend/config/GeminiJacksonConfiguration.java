package com.meterwise.backend.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiJacksonConfiguration {

    /**
     * Dedicated Jackson 2 mapper used by the Gemini integration.
     *
     * Spring Boot 4 uses Jackson 3 by default, so this explicitly
     * supplies the Jackson 2 mapper required by the Gemini client.
     */
    @Bean
    public ObjectMapper geminiObjectMapper() {
        return new ObjectMapper();
    }
}