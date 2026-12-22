package com.meterwise.backend.service.impl;

import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.ModelQualityTier;
import com.meterwise.backend.repository.ModelRepository;
import com.meterwise.backend.service.ModelCatalogueService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class ModelCatalogueServiceImpl implements ModelCatalogueService {

    private final ModelRepository modelRepository;

    public ModelCatalogueServiceImpl(ModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    @Override
    public List<Model> getAllActiveModels() {
        return modelRepository.findByActiveTrueOrderByProviderAscDisplayNameAsc();
    }

    @Override
    public List<Model> getModelsByProvider(ModelProvider provider) {
        return modelRepository.findByProviderAndActiveTrue(provider);
    }

    @Override
    public List<Model> getModelsByQualityTier(ModelQualityTier qualityTier) {
        return modelRepository.findByQualityTierAndActiveTrue(qualityTier);
    }

    @Override
    public Optional<Model> getModelById(Long id) {
        return modelRepository.findById(id)
            .filter(Model::isActive);
    }

    @Override
    public List<Model> getModelsByProviderAndQualityTier(
        ModelProvider provider,
        ModelQualityTier qualityTier
    ) {
        return modelRepository.findByProviderAndQualityTierAndActiveTrue(
            provider,
            qualityTier
        );
    }
}