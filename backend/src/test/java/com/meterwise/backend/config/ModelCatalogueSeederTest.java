package com.meterwise.backend.config;

import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.repository.ModelRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
@SpringBootTest
class ModelCatalogueSeederTest {

    @Autowired
    private ModelCatalogueSeeder seeder;

    @Autowired
    private ModelRepository repository;

    @Test
    void seedingTwiceDoesNotCreateDuplicates() {
        seeder.seedModels();

        long firstCount = repository.count();

        seeder.seedModels();

        long secondCount = repository.count();

        assertEquals(firstCount, secondCount);
        assertTrue(firstCount >= 16);
    }

    @Test
    void batchAndCacheCapabilitiesHaveTheirProviderRates() {
        seeder.seedModels();

        Model haiku = repository.findByProviderAndProviderModelId(
            ModelProvider.ANTHROPIC, "claude-haiku-5-5"
        ).orElseThrow();
        Model mistralSmall = repository.findByProviderAndProviderModelId(
            ModelProvider.MISTRAL, "mistral-small-4"
        ).orElseThrow();
        Model groq20b = repository.findByProviderAndProviderModelId(
            ModelProvider.GROQ, "openai/gpt-oss-20b"
        ).orElseThrow();

        assertTrue(haiku.isSupportsBatch());
        assertEquals(0, new BigDecimal("0.05").compareTo(haiku.getBatchInputPricePerMillion()));
        assertEquals(0, new BigDecimal("0.25").compareTo(haiku.getBatchOutputPricePerMillion()));
        assertTrue(mistralSmall.isSupportsBatch());
        assertEquals(0, new BigDecimal("0.075").compareTo(mistralSmall.getBatchInputPricePerMillion()));
        assertTrue(groq20b.isSupportsPromptCaching());
        assertEquals(0, new BigDecimal("0.09").compareTo(groq20b.getCachedInputPricePerMillion()));
    }

    @Test
    void seededModelsHavePricingProvenance() {
        seeder.seedModels();

        Model model = repository
            .findByProviderAndProviderModelId(
                ModelProvider.DEEPSEEK,
                "deepseek-flash"
            )
            .orElseThrow();

        assertNotNull(model.getPricingSourceUrl());
        assertNotNull(model.getPricingCheckedAt());
        assertNotNull(model.getInputPricePerMillion());
        assertNotNull(model.getOutputPricePerMillion());
        assertEquals(0, new BigDecimal("0.006").compareTo(model.getCachedInputPricePerMillion()));
        assertEquals(0, new BigDecimal("0.30").compareTo(model.getCacheWritePricePerMillion()));
    }
}