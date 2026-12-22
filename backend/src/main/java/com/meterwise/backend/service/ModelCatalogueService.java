package com.meterwise.backend.service;

import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.ModelQualityTier;

import java.util.List;
import java.util.Optional;

public interface ModelCatalogueService {

    List<Model> getAllActiveModels();

    List<Model> getModelsByProvider(ModelProvider provider);

    List<Model> getModelsByQualityTier(ModelQualityTier qualityTier);

    Optional<Model> getModelById(Long id);

    List<Model> getModelsByProviderAndQualityTier(ModelProvider provider, ModelQualityTier qualityTier);
}