package com.meterwise.backend.service;

import com.meterwise.backend.dto.request.CostEstimateRequest;
import com.meterwise.backend.dto.request.ModelRoutingRequest;
import com.meterwise.backend.dto.request.WorkloadLineRequest;
import com.meterwise.backend.dto.response.CostEstimateResponse;
import com.meterwise.backend.dto.response.CostOptimizationResponse;
import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.*;
import com.meterwise.backend.repository.ModelRepository;
import com.meterwise.backend.service.impl.CostEstimationServiceImpl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CostEstimationServiceTest {

    @Mock
    private ModelRepository modelRepository;

    private CostEstimationService costEstimationService;

    private Model currentModel;
    private Model cheaperModel;
    private Model frontierModel;

    @BeforeEach
    void setUp() {

        costEstimationService =
            new CostEstimationServiceImpl(modelRepository);

        currentModel = createModel(
            1L,
            ModelProvider.OPENAI,
            "test-frontier",
            "Test Frontier",
            "10",
            "50",
            ModelQualityTier.FRONTIER
        );

        cheaperModel = createModel(
            2L,
            ModelProvider.MISTRAL,
            "test-economy",
            "Test Economy",
            "0.10",
            "0.10",
            ModelQualityTier.ECONOMY
        );

        frontierModel = createModel(
            3L,
            ModelProvider.ANTHROPIC,
            "test-frontier-2",
            "Test Frontier 2",
            "4",
            "20",
            ModelQualityTier.FRONTIER
        );
    }

    @Test
    void shouldCalculateMonthlyInputAndOutputCostCorrectly() {

        when(modelRepository.findById(1L))
            .thenReturn(Optional.of(currentModel));

        when(modelRepository.findByActiveTrueOrderByProviderAscDisplayNameAsc())
            .thenReturn(List.of(currentModel, cheaperModel, frontierModel));

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                createWorkload(
                    1L,
                    QualityRequirement.MUST_STAY_FRONTIER
                )
            )
        );

        CostEstimateResponse response =
            costEstimationService.estimate(request);

        var workload = response.workloads().get(0);

        assertEquals(
            new BigDecimal("4500.00"),
            workload.currentMonthlyCost()
        );

        assertEquals(
            new BigDecimal("4500.00"),
            response.totalCurrentMonthlyCost()
        );

        assertEquals(
            new BigDecimal("54000.00"),
            response.totalAnnualCost()
        );

        assertEquals(
            0,
            new BigDecimal("2000.00")
                .compareTo(workload.monthlyInputCost())
        );

        assertEquals(
            0,
            new BigDecimal("2500.00")
                .compareTo(workload.monthlyOutputCost())
        );
    }

    @Test
    void shouldOnlyRecommendFrontierModelsWhenRequired() {

        stubStandardCatalogue();

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                createWorkload(
                    1L,
                    QualityRequirement.MUST_STAY_FRONTIER
                )
            )
        );

        CostEstimateResponse response =
            costEstimationService.estimate(request);

        assertTrue(
            response.workloads().get(0).alternatives()
                .stream()
                .allMatch(option ->
                    option.qualityTier() == ModelQualityTier.FRONTIER
                )
        );

        assertFalse(
            response.workloads().get(0).alternatives()
                .stream()
                .anyMatch(option ->
                    option.modelId().equals(2L)
                )
        );
    }

    @Test
    void shouldRecommendEconomyModelsWhenCheapestIsAllowed() {

        stubStandardCatalogue();

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                createWorkload(
                    1L,
                    QualityRequirement.CHEAPEST_THAT_WORKS
                )
            )
        );

        CostEstimateResponse response =
            costEstimationService.estimate(request);

        assertTrue(
            response.workloads().get(0).alternatives()
                .stream()
                .anyMatch(option ->
                    option.qualityTier() == ModelQualityTier.ECONOMY
                )
        );
    }

    @Test
    void shouldRejectInactiveOrMissingModels() {

        when(modelRepository.findById(99L))
            .thenReturn(Optional.empty());

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                new WorkloadLineRequest(
                    99L,
                    100000L,
                    2000L,
                    500L,
                    TaskType.CHAT,
                    QualityRequirement.MUST_STAY_FRONTIER,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO
                )
            )
        );

        assertThrows(
            org.springframework.web.server.ResponseStatusException.class,
            () -> costEstimationService.estimate(request)
        );
    }

    @Test
    void shouldCalculateWeightedRoutingCostCorrectly() {

        when(modelRepository.findById(1L))
            .thenReturn(Optional.of(currentModel));

        when(modelRepository.findById(2L))
            .thenReturn(Optional.of(cheaperModel));

        when(modelRepository.findByActiveTrueOrderByProviderAscDisplayNameAsc())
            .thenReturn(List.of(currentModel, cheaperModel, frontierModel));

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                new WorkloadLineRequest(
                    1L,
                    100000L,
                    2000L,
                    500L,
                    TaskType.CHAT,
                    QualityRequirement.CHEAPEST_THAT_WORKS,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    List.of(
                        new ModelRoutingRequest(
                            1L,
                            new BigDecimal("70")
                        ),
                        new ModelRoutingRequest(
                            2L,
                            new BigDecimal("30")
                        )
                    ),
                    BigDecimal.ZERO
                )
            )
        );

        CostEstimateResponse response =
            costEstimationService.estimate(request);

        CostOptimizationResponse optimization =
            response.workloads().get(0).optimization();

        assertEquals(
            new BigDecimal("4500.00"),
            optimization.baselineMonthlyCost()
        );

        assertEquals(
            new BigDecimal("3157.50"),
            optimization.routedMonthlyCost()
        );

        assertEquals(
            new BigDecimal("1342.50"),
            optimization.routingSavings()
        );

        assertEquals(
            2,
            optimization.routingBreakdown().size()
        );

        assertTrue(optimization.routingApplied());
    }

    @Test
    void shouldRejectRoutingWhenTrafficSharesDoNotTotalOneHundred() {

        when(modelRepository.findById(1L))
            .thenReturn(Optional.of(currentModel));

        when(modelRepository.findById(2L))
            .thenReturn(Optional.of(cheaperModel));

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                new WorkloadLineRequest(
                    1L,
                    100000L,
                    2000L,
                    500L,
                    TaskType.CHAT,
                    QualityRequirement.CHEAPEST_THAT_WORKS,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    List.of(
                        new ModelRoutingRequest(
                            1L,
                            new BigDecimal("70")
                        ),
                        new ModelRoutingRequest(
                            2L,
                            new BigDecimal("20")
                        )
                    ),
                    BigDecimal.ZERO
                )
            )
        );

        assertThrows(
            org.springframework.web.server.ResponseStatusException.class,
            () -> costEstimationService.estimate(request)
        );
    }

    @Test
    void shouldRejectRoutingModelThatDoesNotMeetQualityRequirement() {

        when(modelRepository.findById(1L))
            .thenReturn(Optional.of(currentModel));

        when(modelRepository.findById(2L))
            .thenReturn(Optional.of(cheaperModel));

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                new WorkloadLineRequest(
                    1L,
                    100000L,
                    2000L,
                    500L,
                    TaskType.CHAT,
                    QualityRequirement.MUST_STAY_FRONTIER,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    List.of(
                        new ModelRoutingRequest(
                            1L,
                            new BigDecimal("70")
                        ),
                        new ModelRoutingRequest(
                            2L,
                            new BigDecimal("30")
                        )
                    ),
                    BigDecimal.ZERO
                )
            )
        );

        assertThrows(
            org.springframework.web.server.ResponseStatusException.class,
            () -> costEstimationService.estimate(request)
        );
    }

    @Test
    void shouldRejectDuplicateModelsInRouting() {

        when(modelRepository.findById(1L))
            .thenReturn(Optional.of(currentModel));

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                new WorkloadLineRequest(
                    1L,
                    100000L,
                    2000L,
                    500L,
                    TaskType.CHAT,
                    QualityRequirement.MUST_STAY_FRONTIER,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    List.of(
                        new ModelRoutingRequest(
                            1L,
                            new BigDecimal("50")
                        ),
                        new ModelRoutingRequest(
                            1L,
                            new BigDecimal("50")
                        )
                    ),
                    BigDecimal.ZERO
                )
            )
        );

        assertThrows(
            org.springframework.web.server.ResponseStatusException.class,
            () -> costEstimationService.estimate(request)
        );
    }

    @Test
    void shouldApplyBatchDiscountOnlyToEligibleTraffic() {
        Model model = modelWithPricing(1L, true, false, "10", "20", null, null, "5", "10");
        when(modelRepository.findById(1L)).thenReturn(Optional.of(model));
        when(modelRepository.findByActiveTrueOrderByProviderAscDisplayNameAsc()).thenReturn(List.of(model));
        WorkloadLineRequest workload = new WorkloadLineRequest(
            1L, 100000L, 2000L, 500L, TaskType.CHAT,
            QualityRequirement.MUST_STAY_FRONTIER, BigDecimal.ZERO,
            new BigDecimal("50"), null, BigDecimal.ZERO
        );

        var response = costEstimationService.estimate(new CostEstimateRequest(List.of(workload)));
        var optimization = response.workloads().get(0).optimization();
        assertEquals(new BigDecimal("750.00"), optimization.batchSavings());
        assertEquals(new BigDecimal("2250.00"), optimization.optimizedMonthlyCost());
        assertTrue(optimization.batchApplied());
    }

    @Test
    void shouldUseCacheReadAndWritePricesForRepeatedSynchronousInput() {
        Model model = modelWithPricing(1L, false, true, "10", "50", "1", "12.5", null, null);
        when(modelRepository.findById(1L)).thenReturn(Optional.of(model));
        when(modelRepository.findByActiveTrueOrderByProviderAscDisplayNameAsc()).thenReturn(List.of(model));
        WorkloadLineRequest workload = new WorkloadLineRequest(
            1L, 100000L, 2000L, 500L, TaskType.CHAT,
            QualityRequirement.MUST_STAY_FRONTIER, new BigDecimal("50"),
            BigDecimal.ZERO, null, BigDecimal.ZERO
        );

        var response = costEstimationService.estimate(new CostEstimateRequest(List.of(workload)));
        var optimization = response.workloads().get(0).optimization();
        assertEquals(new BigDecimal("842.50"), optimization.cachingSavings());
        assertEquals(new BigDecimal("3657.50"), optimization.optimizedMonthlyCost());
        assertTrue(optimization.cachingApplied());
    }

    @Test
    void shouldNotDoubleCountBatchCachingAndCommittedCapacity() {
        Model model = modelWithPricing(1L, true, true, "10", "50", "1", "12.5", "5", "25");
        when(modelRepository.findById(1L)).thenReturn(Optional.of(model));
        when(modelRepository.findByActiveTrueOrderByProviderAscDisplayNameAsc()).thenReturn(List.of(model));
        WorkloadLineRequest workload = new WorkloadLineRequest(
            1L, 100000L, 2000L, 500L, TaskType.CHAT,
            QualityRequirement.MUST_STAY_FRONTIER, new BigDecimal("50"),
            new BigDecimal("50"), null, new BigDecimal("50")
        );

        var response = costEstimationService.estimate(new CostEstimateRequest(List.of(workload)));
        var optimization = response.workloads().get(0).optimization();
        BigDecimal contributions = optimization.routingSavings()
            .add(optimization.batchSavings()).add(optimization.cachingSavings())
            .add(optimization.committedCapacitySavings());
        assertEquals(0, optimization.totalSavings().compareTo(contributions));
        assertEquals(0, optimization.baselineMonthlyCost().subtract(contributions)
            .compareTo(optimization.optimizedMonthlyCost()));
        assertEquals(new BigDecimal("1125.00"), optimization.batchSavings());
        assertEquals(new BigDecimal("421.25"), optimization.cachingSavings());
        assertEquals(new BigDecimal("182.88"), optimization.committedCapacitySavings());
    }

    private Model modelWithPricing(Long id, boolean supportsBatch, boolean supportsCaching,
            String input, String output, String cached, String cacheWrite,
            String batchInput, String batchOutput) {
        Model model = new Model(ModelProvider.OPENAI, "priced-model", "Priced model",
            new BigDecimal(input), new BigDecimal(output), ModelQualityTier.FRONTIER,
            supportsCaching, supportsBatch, cached == null ? null : new BigDecimal(cached),
            batchInput == null ? null : new BigDecimal(batchInput),
            batchOutput == null ? null : new BigDecimal(batchOutput), null, LocalDate.now(),
            cacheWrite == null ? null : new BigDecimal(cacheWrite), null, null);
        try {
            var field = Model.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(model, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
        return model;
    }

    @Test
    void shouldApplyCommittedCapacityDiscountToEligibleTraffic() {

        stubStandardCatalogue();

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                new WorkloadLineRequest(
                    1L,
                    100000L,
                    2000L,
                    500L,
                    TaskType.CHAT,
                    QualityRequirement.MUST_STAY_FRONTIER,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    null,
                    new BigDecimal("50")
                )
            )
        );

        CostEstimateResponse response =
            costEstimationService.estimate(request);

        CostOptimizationResponse optimization =
            response.workloads().get(0).optimization();

        assertEquals(
            new BigDecimal("450.00"),
            optimization.committedCapacitySavings()
        );

        assertEquals(
            new BigDecimal("4050.00"),
            optimization.optimizedMonthlyCost()
        );

        assertTrue(optimization.committedCapacityApplied());
    }

    @Test
    void shouldReconcileAllSavingsContributions() {

        stubStandardCatalogue();

        CostEstimateRequest request = new CostEstimateRequest(
            List.of(
                new WorkloadLineRequest(
                    1L,
                    100000L,
                    2000L,
                    500L,
                    TaskType.CHAT,
                    QualityRequirement.MUST_STAY_FRONTIER,
                    BigDecimal.ZERO,
                    BigDecimal.ZERO,
                    null,
                    new BigDecimal("50")
                )
            )
        );

        CostEstimateResponse response =
            costEstimationService.estimate(request);

        CostOptimizationResponse optimization =
            response.workloads().get(0).optimization();

        BigDecimal contributionTotal =
            optimization.routingSavings()
                .add(optimization.batchSavings())
                .add(optimization.cachingSavings())
                .add(optimization.committedCapacitySavings());

        assertEquals(
            0,
            optimization.totalSavings().compareTo(contributionTotal)
        );

        assertEquals(
            0,
            optimization.baselineMonthlyCost()
                .subtract(optimization.totalSavings())
                .compareTo(optimization.optimizedMonthlyCost())
        );
    }

    private void stubStandardCatalogue() {

        when(modelRepository.findById(1L))
            .thenReturn(Optional.of(currentModel));

        when(modelRepository.findByActiveTrueOrderByProviderAscDisplayNameAsc())
            .thenReturn(List.of(currentModel, cheaperModel, frontierModel));
    }

    private WorkloadLineRequest createWorkload(
        Long modelId,
        QualityRequirement qualityRequirement
    ) {

        return new WorkloadLineRequest(
            modelId,
            100000L,
            2000L,
            500L,
            TaskType.CHAT,
            qualityRequirement,
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );
    }

    private Model createModel(
        Long id,
        ModelProvider provider,
        String providerModelId,
        String displayName,
        String inputPrice,
        String outputPrice,
        ModelQualityTier qualityTier
    ) {

        Model model = new Model(
            provider,
            providerModelId,
            displayName,
            new BigDecimal(inputPrice),
            new BigDecimal(outputPrice),
            qualityTier,
            false,
            false,
            null,
            null,
            null,
            null,
            LocalDate.now(),
            null,
            null,
            null
        );

        try {
            var field = Model.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(model, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }

        return model;
    }
}