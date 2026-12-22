# Pricing Sources

**Catalogue snapshot:** 2026-12-22  
**Currency:** USD  
**Unit:** USD per 1 million tokens  
**Pricing basis:** Public API list pricing; excludes negotiated enterprise discounts.

## Official sources

| Provider | Official source |
|---|---|
| OpenAI | https://platform.openai.com/pricing/ |
| Anthropic | https://platform.claude.com/docs/en/about-claude/pricing |
| Google Gemini | https://ai.google.dev/gemini-api/docs/pricing |
| Mistral | https://docs.mistral.ai/inference/pricing |
| DeepSeek | https://api-docs.deepseek.com/quick_start/pricing/ |
| Groq | https://console.groq.com/docs/models |

## Pricing assumptions

- All stored prices are USD per million tokens.
- Prices represent public API pricing, not negotiated enterprise rates.
- DeepSeek uses peak-hour prices as a conservative estimate. Its off-peak prices are lower.
- Anthropic cache-write pricing uses the published five-minute cache-write rate. One-hour cache writes are not represented by the current schema.
- Google caching is disabled in the initial optimizer catalogue because storage charges require an additional cost component.
- Google batch prices are represented where the published batch rates are available.
- Groq models with contact-sales-only pricing are excluded.
- Model prices are checked on 2026-12-22. Effective dates remain unspecified unless explicitly documented.
- Prices can change. Recheck provider documentation before using the catalogue for production billing estimates.

## Known limitations

The current schema represents one standard input price, one output price, one cache-write price, one cached-input price and one batch price per direction.

It does not yet represent:
- Different cache-write durations.
- Cache storage billed per token-hour.
- Different prices above context-length thresholds.
- Dynamic peak/off-peak pricing.
- Regional processing surcharges.
- Negotiated enterprise rates.

The cost engine must not apply an optimization where its pricing rules cannot represent the actual provider charge.
