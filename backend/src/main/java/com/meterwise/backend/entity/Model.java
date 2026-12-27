
package com.meterwise.backend.entity;

import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.ModelQualityTier;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "models",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_provider_model",
            columnNames = {"provider", "provider_model_id"}
        )
    }
)
public class Model {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ModelProvider provider;

    @Column(name = "provider_model_id", nullable = false, length = 150)
    private String providerModelId;

    @Column(nullable = false, length = 150)
    private String displayName;

    @Column(
        name = "input_price_per_million",
        nullable = false,
        precision = 12,
        scale = 6
    )
    private BigDecimal inputPricePerMillion;

    @Column(
        name = "output_price_per_million",
        nullable = false,
        precision = 12,
        scale = 6
    )
    private BigDecimal outputPricePerMillion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ModelQualityTier qualityTier;

    @Column(nullable = false)
    private boolean supportsPromptCaching;

    @Column(nullable = false)
    private boolean supportsBatch;

    @Column(nullable = false)
    private boolean active = true;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @Column(name = "cached_input_price_per_million", precision = 12, scale = 6)
    private BigDecimal cachedInputPricePerMillion;

    @Column(name = "batch_input_price_per_million", precision = 12, scale = 6)
    private BigDecimal batchInputPricePerMillion;

    @Column(name = "batch_output_price_per_million", precision = 12, scale = 6)
    private BigDecimal batchOutputPricePerMillion;

    @Column(name = "pricing_source_url", length = 500)
    private String pricingSourceUrl;

    @Column(name = "pricing_checked_at")
    private LocalDate pricingCheckedAt;

    @Column(name = "cache_write_price_per_million", precision = 12, scale = 6)
    private BigDecimal cacheWritePricePerMillion;

    @Column(name = "pricing_effective_from")
    private LocalDate pricingEffectiveFrom;

    @Column(name = "pricing_effective_to")
    private LocalDate pricingEffectiveTo;
    protected Model() {
        // Required by JPA
    }

    public Model(
        ModelProvider provider,
        String providerModelId,
        String displayName,
        BigDecimal inputPricePerMillion,
        BigDecimal outputPricePerMillion,
        ModelQualityTier qualityTier,
        boolean supportsPromptCaching,
        boolean supportsBatch,
        BigDecimal cachedInputPricePerMillion,
        BigDecimal batchInputPricePerMillion,
        BigDecimal batchOutputPricePerMillion,
        String pricingSourceUrl,
        LocalDate pricingCheckedAt, BigDecimal cacheWritePricePerMillion,
        LocalDate pricingEffectiveFrom,
        LocalDate pricingEffectiveTo
    ) {
        this.provider = provider;
        this.providerModelId = providerModelId;
        this.displayName = displayName;
        this.inputPricePerMillion = inputPricePerMillion;
        this.outputPricePerMillion = outputPricePerMillion;
        this.qualityTier = qualityTier;
        this.supportsPromptCaching = supportsPromptCaching;
        this.supportsBatch = supportsBatch;
        this.active = true;
        this.cachedInputPricePerMillion = cachedInputPricePerMillion;
        this.batchInputPricePerMillion = batchInputPricePerMillion;
        this.batchOutputPricePerMillion = batchOutputPricePerMillion;
        this.pricingSourceUrl = pricingSourceUrl;
        this.pricingCheckedAt = pricingCheckedAt;
        this.cacheWritePricePerMillion = cacheWritePricePerMillion;
        this.pricingEffectiveFrom = pricingEffectiveFrom;
        this.pricingEffectiveTo = pricingEffectiveTo;
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public ModelProvider getProvider() {
        return provider;
    }

    public String getProviderModelId() {
        return providerModelId;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigDecimal getInputPricePerMillion() {
        return inputPricePerMillion;
    }

    public BigDecimal getOutputPricePerMillion() {
        return outputPricePerMillion;
    }

    public ModelQualityTier getQualityTier() {
        return qualityTier;
    }

    public boolean isSupportsPromptCaching() {
        return supportsPromptCaching;
    }

    public boolean isSupportsBatch() {
        return supportsBatch;
    }

    public boolean isActive() {
        return active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public BigDecimal getCachedInputPricePerMillion() {
        return cachedInputPricePerMillion;
    }

    public BigDecimal getBatchInputPricePerMillion() {
        return batchInputPricePerMillion;
    }

    public BigDecimal getBatchOutputPricePerMillion() {
        return batchOutputPricePerMillion;
    }

    public String getPricingSourceUrl() {
        return pricingSourceUrl;
    }

    public LocalDate getPricingCheckedAt() {
        return pricingCheckedAt;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
    public BigDecimal getCacheWritePricePerMillion() {
        return cacheWritePricePerMillion;
    }

    public LocalDate getPricingEffectiveFrom() {
        return pricingEffectiveFrom;
    }

    public LocalDate getPricingEffectiveTo() {
        return pricingEffectiveTo;
    }

    
    public void updateCatalogueData(
        String displayName2,
        BigDecimal price,
        BigDecimal price2,
        ModelQualityTier tier,
        boolean caching,
        boolean batch,
        BigDecimal price3,
        BigDecimal price4,
        BigDecimal price5,
        BigDecimal price6,
        String sourceUrl,
        LocalDate checkedAt,
        LocalDate effectiveFrom,
        LocalDate effectiveTo
    ) {
        this.displayName = displayName2;
        this.inputPricePerMillion = price;
        this.outputPricePerMillion = price2;
        this.qualityTier = tier;
        this.supportsPromptCaching = caching;
        this.supportsBatch = batch;

        this.cachedInputPricePerMillion = price3;
        this.batchInputPricePerMillion = price4;
        this.batchOutputPricePerMillion = price5;
        this.cacheWritePricePerMillion = price6;

        this.pricingEffectiveFrom = effectiveFrom;
        this.pricingEffectiveTo = effectiveTo;
        this.pricingSourceUrl = sourceUrl;
        this.pricingCheckedAt = checkedAt;
    }

}
