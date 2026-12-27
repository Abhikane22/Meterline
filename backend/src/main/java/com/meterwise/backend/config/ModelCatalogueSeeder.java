package com.meterwise.backend.config;

import com.meterwise.backend.entity.Model;
import com.meterwise.backend.enums.ModelProvider;
import com.meterwise.backend.enums.ModelQualityTier;
import com.meterwise.backend.repository.ModelRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Component
public class ModelCatalogueSeeder implements ApplicationRunner {

    private static final LocalDate CHECKED_AT =
        LocalDate.of(2026, 12, 26);

    private final ModelRepository modelRepository;

    public ModelCatalogueSeeder(ModelRepository modelRepository) {
        this.modelRepository = modelRepository;
    }

    private record ModelSeed(
        ModelProvider provider,
        String modelId,
        String displayName,
        String inputPrice,
        String outputPrice,
        ModelQualityTier tier,
        boolean caching,
        boolean batch,
        String cachedInputPrice,
        String batchInputPrice,
        String batchOutputPrice,
        String cacheWritePrice,
        String sourceUrl,
        LocalDate effectiveFrom,
        LocalDate effectiveTo
    ) {}

    private static BigDecimal price(String value) {
        return value == null ? null : new BigDecimal(value);
    }

    private static final String OPENAI_URL =
        "https://developers.openai.com/api/docs/pricing";

    private static final String ANTHROPIC_URL =
        "https://platform.claude.com/docs/en/about-claude/pricing";

    private static final String GOOGLE_URL =
        "https://ai.google.dev/gemini-api/docs/pricing";

    private static final String MISTRAL_URL =
        "https://docs.mistral.ai/inference/pricing";

    private static final String DEEPSEEK_URL =
        "https://api-docs.deepseek.com/quick_start/pricing/";

    private static final String GROQ_URL =
        "https://console.groq.com/docs/models";

    private List<ModelSeed> initialModels() {
        return List.of(

            // OPENAI
            new ModelSeed(
                ModelProvider.OPENAI, "gpt-6-astra", "GPT-6 Astra",
                "10.00", "50.00", ModelQualityTier.FRONTIER,
                true, true, "1.00", "5.00", "25.00", "12.50",
                OPENAI_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.OPENAI, "gpt-6.1-sol", "GPT-6.1 Sol",
                "2.00", "10.00", ModelQualityTier.BALANCED,
                true, true, "0.10", "1.00", "5.00", "2.50",
                OPENAI_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.OPENAI, "gpt-6-luna", "GPT-6 Luna",
                "0.10", "0.50", ModelQualityTier.ECONOMY,
                true, true, "0.01", "0.05", "0.25", "0.125",
                OPENAI_URL, null, null
            ),

            // ANTHROPIC
            new ModelSeed(
                ModelProvider.ANTHROPIC, "claude-opus-5-6",
                "Claude Opus 5.6",
                "4.00", "20.00", ModelQualityTier.FRONTIER,
                true, true, "0.20", "2.00", "10.00", "5.00",
                ANTHROPIC_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.ANTHROPIC, "claude-sonnet-5-6",
                "Claude Sonnet 5.6",
                "2.00", "10.00", ModelQualityTier.BALANCED,
                true, true, "0.10", "1.00", "5.00", "2.50",
                ANTHROPIC_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.ANTHROPIC, "claude-haiku-5-5",
                "Claude Haiku 5.5",
                "0.10", "0.50", ModelQualityTier.ECONOMY,
                true, true, "0.01", "0.05", "0.25", "0.125",
                ANTHROPIC_URL, null, null
            ),

            // GOOGLE
            new ModelSeed(
                ModelProvider.GOOGLE, "gemini-4-carbon",
                "Gemini 4 Carbon",
                "4.00", "20.00", ModelQualityTier.FRONTIER,
                false, false, null, null, null, null,
                GOOGLE_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.GOOGLE, "gemini-3.1-pro-preview",
                "Gemini 3.1 Pro Preview",
                "2.00", "12.00", ModelQualityTier.BALANCED,
                false, true, null, "1.00", "6.00", null,
                GOOGLE_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.GOOGLE, "gemini-3.1-flash-lite",
                "Gemini 3.1 Flash-Lite",
                "0.25", "1.50", ModelQualityTier.ECONOMY,
                false, true, null, "0.125", "0.75", null,
                GOOGLE_URL, null, null
            ),

            // MISTRAL
            new ModelSeed(
                ModelProvider.MISTRAL, "mistral-large-4",
                "Mistral Large 4",
                "0.70", "2.10", ModelQualityTier.FRONTIER,
                true, true, "0.07", "0.35", "1.05", "0.70",
                MISTRAL_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.MISTRAL, "mistral-small-4",
                "Mistral Small 4",
                "0.15", "0.60", ModelQualityTier.BALANCED,
                false, true, null, "0.075", "0.30", null,
                MISTRAL_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.MISTRAL, "ministral-3-3b",
                "Ministral 3 3B",
                "0.10", "0.10", ModelQualityTier.ECONOMY,
                false, true, null, "0.05", "0.05", null,
                MISTRAL_URL, null, null
            ),

            // DEEPSEEK — conservative peak rates
            new ModelSeed(
                ModelProvider.DEEPSEEK, "deepseek-v4-pro",
                "DeepSeek V4 Pro",
                "1.32", "3.96", ModelQualityTier.FRONTIER,
                true, false, "0.044", null, null, "1.32",
                DEEPSEEK_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.DEEPSEEK, "deepseek-flash",
                "DeepSeek V4.1 Flash",
                "0.30", "1.20", ModelQualityTier.ECONOMY,
                true, false, "0.006", null, null, "0.30",
                DEEPSEEK_URL, null, null
            ),

            // GROQ — publicly priced production models
            new ModelSeed(
                ModelProvider.GROQ, "openai/gpt-oss-120b",
                "GPT OSS 120B (Groq)",
                "0.33", "0.71", ModelQualityTier.FRONTIER,
                true, false, "0.17", null, null, "0.33",
                GROQ_URL, null, null
            ),
            new ModelSeed(
                ModelProvider.GROQ, "openai/gpt-oss-20b",
                "GPT OSS 20B (Groq)",
                "0.17", "0.36", ModelQualityTier.ECONOMY,
                true, false, "0.09", null, null, "0.17",
                GROQ_URL, null, null
            )
        );
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        seedModels();
    }

    @Transactional
    public void seedModels() {
        for (ModelSeed seed : initialModels()) {
            Model model = modelRepository
                .findByProviderAndProviderModelId(
                    seed.provider(),
                    seed.modelId()
                )
                .orElseGet(() -> new Model(
                    seed.provider(),
                    seed.modelId(),
                    seed.displayName(),
                    price(seed.inputPrice()),
                    price(seed.outputPrice()),
                    seed.tier(),
                    seed.caching(),
                    seed.batch(),
                    price(seed.cachedInputPrice()),
                    price(seed.batchInputPrice()),
                    price(seed.batchOutputPrice()),
                    seed.sourceUrl(),
                    CHECKED_AT,
                    price(seed.cacheWritePrice()),
                    seed.effectiveFrom(),
                    seed.effectiveTo()
                ));

            model.updateCatalogueData(
                seed.displayName(),
                price(seed.inputPrice()),
                price(seed.outputPrice()),
                seed.tier(),
                seed.caching(),
                seed.batch(),
                price(seed.cachedInputPrice()),
                price(seed.batchInputPrice()),
                price(seed.batchOutputPrice()),
                price(seed.cacheWritePrice()),
                seed.sourceUrl(),
                CHECKED_AT,
                seed.effectiveFrom(),
                seed.effectiveTo()
            );

            modelRepository.save(model);
        }
    }
}