package com.meterwise.backend.controller;

import com.meterwise.backend.dto.response.ModelResponse;
import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.ModelQualityTier;
import com.meterwise.backend.service.ModelCatalogueService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/v1/models")
public class ModelController {

    private final ModelCatalogueService modelCatalogueService;

    public ModelController(ModelCatalogueService modelCatalogueService) {
        this.modelCatalogueService = modelCatalogueService;
    }

    @GetMapping
    public List<ModelResponse> getModels(
        @RequestParam(required = false) ModelProvider provider,
        @RequestParam(required = false) ModelQualityTier qualityTier
    ) {
        List<Model> models;

        if (provider != null && qualityTier != null) {
            models = modelCatalogueService.getModelsByProviderAndQualityTier(
                provider,
                qualityTier
            );
        } else if (provider != null) {
            models = modelCatalogueService.getModelsByProvider(provider);
        } else if (qualityTier != null) {
            models = modelCatalogueService.getModelsByQualityTier(qualityTier);
        } else {
            models = modelCatalogueService.getAllActiveModels();
        }

        return models.stream()
            .map(ModelResponse::from)
            .toList();
    }

    @GetMapping("/{id}")
    public ModelResponse getModelById(@PathVariable Long id) {
        Model model = modelCatalogueService.getModelById(id)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Model not found with id: " + id
            ));

        return ModelResponse.from(model);
    }
}