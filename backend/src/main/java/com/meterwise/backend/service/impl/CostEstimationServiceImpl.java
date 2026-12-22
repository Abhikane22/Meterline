package com.meterwise.backend.service.impl;

import com.meterwise.backend.dto.request.CostEstimateRequest;
import com.meterwise.backend.dto.request.ModelRoutingRequest;
import com.meterwise.backend.dto.request.WorkloadLineRequest;
import com.meterwise.backend.dto.response.CostEstimateResponse;
import com.meterwise.backend.dto.response.CostOptimizationResponse;
import com.meterwise.backend.dto.response.ModelCostOptionResponse;
import com.meterwise.backend.dto.response.RoutingCostResponse;
import com.meterwise.backend.dto.response.WorkloadCostResponse;
import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelQualityTier;
import com.meterwise.backend.enums.QualityRequirement;
import com.meterwise.backend.repository.ModelRepository;
import com.meterwise.backend.service.CostEstimationService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional(readOnly = true)
public class CostEstimationServiceImpl implements CostEstimationService {

    private static final BigDecimal MILLION =
        new BigDecimal("1000000");

    private static final BigDecimal HUNDRED =
        new BigDecimal("100");

    private static final BigDecimal CACHE_HIT_RATE =
        new BigDecimal("0.95");

    private static final BigDecimal CACHE_WRITE_RATE =
        new BigDecimal("0.05");

    private static final BigDecimal COMMITTED_CAPACITY_DISCOUNT =
        new BigDecimal("0.20");

    private static final int CALCULATION_SCALE = 12;

    private final ModelRepository modelRepository;

    public CostEstimationServiceImpl(ModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    @Override
    public CostEstimateResponse estimate(CostEstimateRequest request) {

        List<WorkloadCostResponse> results = new ArrayList<>();

        BigDecimal totalBaseline = BigDecimal.ZERO;
        BigDecimal totalOptimized = BigDecimal.ZERO;

        for (WorkloadLineRequest workload : request.workloads()) {

            Model currentModel = findActiveModel(workload.modelId());

            BigDecimal inputCost = tokenCost(
                workload.requestsPerMonth(),
                workload.averageInputTokens(),
                currentModel.getInputPricePerMillion()
            );

            BigDecimal outputCost = tokenCost(
                workload.requestsPerMonth(),
                workload.averageOutputTokens(),
                currentModel.getOutputPricePerMillion()
            );

            BigDecimal baseline = money(
                inputCost.add(outputCost)
            );

            CostOptimizationResponse optimization =
                calculateOptimization(workload, currentModel, baseline);

            List<ModelCostOptionResponse> alternatives =
                findAlternatives(workload, currentModel, baseline);

            results.add(new WorkloadCostResponse(
                currentModel.getId(),
                currentModel.getDisplayName(),
                workload.taskType(),
                workload.qualityRequirement(),
                workload.requestsPerMonth(),
                workload.averageInputTokens(),
                workload.averageOutputTokens(),
                money(inputCost),
                money(outputCost),
                baseline,
                optimization,
                alternatives
            ));

            totalBaseline = totalBaseline.add(baseline);

            totalOptimized = totalOptimized.add(
                optimization.optimizedMonthlyCost()
            );
        }

        totalBaseline = money(totalBaseline);
        totalOptimized = money(totalOptimized);

        BigDecimal totalSavings = money(
            totalBaseline.subtract(totalOptimized)
        );

        return new CostEstimateResponse(
            results.size(),
            totalBaseline,
            totalOptimized,
            totalSavings,
            percentage(totalSavings, totalBaseline),
            money(totalBaseline.multiply(new BigDecimal("12"))),
            money(totalSavings.multiply(new BigDecimal("12"))),
            results
        );
    }

    private CostOptimizationResponse calculateOptimization(
        WorkloadLineRequest workload,
        Model currentModel,
        BigDecimal originalBaseline
    ) {

        List<RouteAllocation> allocations =
            resolveRouting(workload, currentModel);

        BigDecimal batchShare =
            fraction(workload.batchEligibleSharePercent());

        BigDecimal repeatedShare =
            fraction(workload.repeatedPrefixSharePercent());

        BigDecimal committedShare =
            fraction(workload.committedCapacitySharePercent());

        BigDecimal routedBaseline = BigDecimal.ZERO;

        BigDecimal batchSavings = BigDecimal.ZERO;
        BigDecimal cachingSavings = BigDecimal.ZERO;
        BigDecimal committedSavings = BigDecimal.ZERO;

        boolean cachingApplied = false;
        boolean batchApplied = false;
        boolean committedApplied = false;

        List<RoutingCostResponse> routingBreakdown =
            new ArrayList<>();

        for (RouteAllocation allocation : allocations) {

            Model model = allocation.model();
            BigDecimal routeShare = allocation.share();

            // Calculate the original cost for this model's
            // allocated traffic before any optimization.
            BigDecimal routeInputCost = tokenCost(
                workload.requestsPerMonth(),
                workload.averageInputTokens(),
                model.getInputPricePerMillion()
            ).multiply(routeShare);

            BigDecimal routeOutputCost = tokenCost(
                workload.requestsPerMonth(),
                workload.averageOutputTokens(),
                model.getOutputPricePerMillion()
            ).multiply(routeShare);

            BigDecimal routeBaseline = routeInputCost
                .add(routeOutputCost);

            routedBaseline = routedBaseline.add(routeBaseline);

            routingBreakdown.add(new RoutingCostResponse(
                model.getId(),
                model.getDisplayName(),
                allocation.trafficSharePercent(),
                money(routeBaseline)
            ));

            // Batch pricing is used only when the model has
            // valid batch prices and explicitly supports batch.
            boolean supportsBatch =
                batchShare.compareTo(BigDecimal.ZERO) > 0
                    && model.isSupportsBatch()
                    && model.getBatchInputPricePerMillion() != null
                    && model.getBatchOutputPricePerMillion() != null;

            BigDecimal effectiveBatchShare =
                supportsBatch ? batchShare : BigDecimal.ZERO;

            BigDecimal synchronousShare =
                BigDecimal.ONE.subtract(effectiveBatchShare);

            BigDecimal batchCost = BigDecimal.ZERO;

            if (supportsBatch) {

                BigDecimal normalBatchInputCost =
                    routeInputCost.multiply(effectiveBatchShare);

                BigDecimal normalBatchOutputCost =
                    routeOutputCost.multiply(effectiveBatchShare);

                BigDecimal discountedBatchInputCost = tokenCost(
                    workload.requestsPerMonth(),
                    workload.averageInputTokens(),
                    model.getBatchInputPricePerMillion()
                ).multiply(routeShare).multiply(effectiveBatchShare);

                BigDecimal discountedBatchOutputCost = tokenCost(
                    workload.requestsPerMonth(),
                    workload.averageOutputTokens(),
                    model.getBatchOutputPricePerMillion()
                ).multiply(routeShare).multiply(effectiveBatchShare);

                batchCost = discountedBatchInputCost
                    .add(discountedBatchOutputCost);

                batchSavings = batchSavings
                    .add(normalBatchInputCost)
                    .add(normalBatchOutputCost)
                    .subtract(batchCost);

                batchApplied = true;
            }

            // The remaining traffic is synchronous.
            BigDecimal synchronousInputCost =
                routeInputCost.multiply(synchronousShare);

            BigDecimal synchronousOutputCost =
                routeOutputCost.multiply(synchronousShare);

            BigDecimal optimizedSynchronousInput =
                synchronousInputCost;

            // Cache only the repeated input portion of
            // synchronous traffic.
            boolean supportsCaching =
                repeatedShare.compareTo(BigDecimal.ZERO) > 0
                    && synchronousShare.compareTo(BigDecimal.ZERO) > 0
                    && model.isSupportsPromptCaching()
                    && model.getCachedInputPricePerMillion() != null
                    && model.getCacheWritePricePerMillion() != null;

            if (supportsCaching) {

                BigDecimal repeatedInputCost =
                    synchronousInputCost.multiply(repeatedShare);

                BigDecimal normalInputCost =
                    synchronousInputCost.subtract(repeatedInputCost);

                BigDecimal cachedHitCost = tokenCost(
                    workload.requestsPerMonth(),
                    workload.averageInputTokens(),
                    model.getCachedInputPricePerMillion()
                )
                    .multiply(routeShare)
                    .multiply(synchronousShare)
                    .multiply(repeatedShare)
                    .multiply(CACHE_HIT_RATE);

                BigDecimal cacheWriteCost = tokenCost(
                    workload.requestsPerMonth(),
                    workload.averageInputTokens(),
                    model.getCacheWritePricePerMillion()
                )
                    .multiply(routeShare)
                    .multiply(synchronousShare)
                    .multiply(repeatedShare)
                    .multiply(CACHE_WRITE_RATE);

                optimizedSynchronousInput = normalInputCost
                    .add(cachedHitCost)
                    .add(cacheWriteCost);

                cachingSavings = cachingSavings.add(
                    synchronousInputCost.subtract(
                        optimizedSynchronousInput
                    )
                );

                cachingApplied = true;
            }

            // Committed capacity applies to the remaining
            // synchronous cost after caching.
            // Batch traffic is excluded to avoid overlapping discounts.
            BigDecimal remainingSynchronousCost =
                optimizedSynchronousInput.add(synchronousOutputCost);

            BigDecimal routeCommittedSavings =
                remainingSynchronousCost
                    .multiply(committedShare)
                    .multiply(COMMITTED_CAPACITY_DISCOUNT);

            committedSavings = committedSavings.add(
                routeCommittedSavings
            );

            if (committedShare.compareTo(BigDecimal.ZERO) > 0
                    && remainingSynchronousCost.compareTo(BigDecimal.ZERO) > 0) {
                committedApplied = true;
            }

        }

        // Round each contribution independently to currency precision.
        routedBaseline = money(routedBaseline);
        batchSavings = money(batchSavings);
        cachingSavings = money(cachingSavings);
        committedSavings = money(committedSavings);

        BigDecimal routingSavings = money(
            originalBaseline.subtract(routedBaseline)
        );

        // Reconcile savings from the four independent contributions.
        BigDecimal totalSavings = money(
            routingSavings
                .add(batchSavings)
                .add(cachingSavings)
                .add(committedSavings)
        );

        BigDecimal optimizedMonthlyCost = money(
            originalBaseline.subtract(totalSavings)
        );

        boolean routingApplied =
            workload.routing() != null
                && !workload.routing().isEmpty();

        return new CostOptimizationResponse(
            originalBaseline,
            routedBaseline,
            routingSavings,
            cachingSavings,
            batchSavings,
            committedSavings,
            optimizedMonthlyCost,
            totalSavings,
            percentage(totalSavings, originalBaseline),
            routingApplied,
            cachingApplied,
            batchApplied,
            committedApplied,
            List.copyOf(routingBreakdown)
        );
    }

    private List<RouteAllocation> resolveRouting(
        WorkloadLineRequest workload,
        Model currentModel
    ) {

        List<ModelRoutingRequest> requestedRoutes =
            workload.routing();

        // No explicit routing means 100% traffic on the current model.
        if (requestedRoutes == null || requestedRoutes.isEmpty()) {
            return List.of(
                new RouteAllocation(
                    currentModel,
                    BigDecimal.ONE,
                    HUNDRED
                )
            );
        }

        Set<Long> seenModelIds = new HashSet<>();

        BigDecimal totalPercentage = BigDecimal.ZERO;

        List<RouteAllocation> allocations = new ArrayList<>();

        for (ModelRoutingRequest route : requestedRoutes) {

            if (!seenModelIds.add(route.modelId())) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Duplicate model ID in routing: " + route.modelId()
                );
            }

            Model model = findActiveModel(route.modelId());

            if (!isQualityEligible(
                model.getQualityTier(),
                workload.qualityRequirement()
            )) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Model " + model.getDisplayName()
                        + " does not satisfy quality requirement "
                        + workload.qualityRequirement()
                );
            }

            BigDecimal trafficPercentage =
                route.trafficSharePercent();

            totalPercentage = totalPercentage.add(trafficPercentage);

            allocations.add(new RouteAllocation(
                model,
                fraction(trafficPercentage),
                trafficPercentage
            ));
        }

        if (totalPercentage.compareTo(HUNDRED) != 0) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Routing traffic shares must total exactly 100%. "
                    + "Received: " + totalPercentage + "%"
            );
        }

        return allocations;
    }

    private Model findActiveModel(Long modelId) {

        return modelRepository.findById(modelId)
            .filter(Model::isActive)
            .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Active model not found with ID: " + modelId
            ));
    }

    private List<ModelCostOptionResponse> findAlternatives(
        WorkloadLineRequest workload,
        Model currentModel,
        BigDecimal currentCost
    ) {

        return modelRepository
            .findByActiveTrueOrderByProviderAscDisplayNameAsc()
            .stream()
            .filter(model -> isQualityEligible(
                model.getQualityTier(),
                workload.qualityRequirement()
            ))
            .filter(model -> !model.getId().equals(currentModel.getId()))
            .map(model -> {

                BigDecimal input = tokenCost(
                    workload.requestsPerMonth(),
                    workload.averageInputTokens(),
                    model.getInputPricePerMillion()
                );

                BigDecimal output = tokenCost(
                    workload.requestsPerMonth(),
                    workload.averageOutputTokens(),
                    model.getOutputPricePerMillion()
                );

                BigDecimal cost = money(input.add(output));

                BigDecimal savings = money(
                    currentCost.subtract(cost)
                );

                return new ModelCostOptionResponse(
                    model.getId(),
                    model.getProvider(),
                    model.getProviderModelId(),
                    model.getDisplayName(),
                    model.getQualityTier(),
                    cost,
                    savings,
                    percentage(savings, currentCost)
                );
            })
            .sorted(Comparator.comparing(
                ModelCostOptionResponse::monthlyCost
            ))
            .limit(3)
            .toList();
    }

    private boolean isQualityEligible(
        ModelQualityTier tier,
        QualityRequirement requirement
    ) {

        return switch (requirement) {

            case MUST_STAY_FRONTIER ->
                tier == ModelQualityTier.FRONTIER;

            case GOOD_ENOUGH ->
                tier == ModelQualityTier.FRONTIER
                    || tier == ModelQualityTier.BALANCED;

            case CHEAPEST_THAT_WORKS ->
                true;
        };
    }

    private BigDecimal tokenCost(
        Long requests,
        Long tokensPerRequest,
        BigDecimal pricePerMillion
    ) {

        return BigDecimal.valueOf(requests)
            .multiply(BigDecimal.valueOf(tokensPerRequest))
            .multiply(pricePerMillion)
            .divide(
                MILLION,
                CALCULATION_SCALE,
                RoundingMode.HALF_UP
            );
    }

    private BigDecimal fraction(BigDecimal percentage) {

        return percentage.divide(
            HUNDRED,
            CALCULATION_SCALE,
            RoundingMode.HALF_UP
        );
    }

    private BigDecimal percentage(
        BigDecimal savings,
        BigDecimal baseline
    ) {

        if (baseline.compareTo(BigDecimal.ZERO) == 0) {
            return new BigDecimal("0.00");
        }

        return savings.multiply(HUNDRED)
            .divide(baseline, 2, RoundingMode.HALF_UP);
    }

    private BigDecimal money(BigDecimal amount) {

        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private record RouteAllocation(
        Model model,
        BigDecimal share,
        BigDecimal trafficSharePercent
    ) {
    }
}