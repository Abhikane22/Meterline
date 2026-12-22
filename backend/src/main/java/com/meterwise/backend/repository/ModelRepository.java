package com.meterwise.backend.repository;

import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.ModelQualityTier;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ModelRepository extends JpaRepository<Model, Long> {

    List<Model> findByActiveTrueOrderByProviderAscDisplayNameAsc();

    List<Model> findByProviderAndActiveTrue(ModelProvider provider);

    List<Model> findByQualityTierAndActiveTrue(ModelQualityTier qualityTier);
    List<Model> findByProviderAndQualityTierAndActiveTrue(
        ModelProvider provider,
        ModelQualityTier qualityTier
    );
    Optional<Model> findByProviderAndProviderModelId(
        ModelProvider provider,
        String providerModelId
    );

    boolean existsByProviderAndProviderModelId(
        ModelProvider provider,
        String providerModelId
    );
}