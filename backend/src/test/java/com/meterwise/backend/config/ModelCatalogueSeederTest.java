package com.meterwise.backend.config;

import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.repository.ModelRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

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
    }
}