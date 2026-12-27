# Pricing sources

**Seeded snapshot date:** 2026-12-26

**Official source audit:** 2026-12-27

**Unit:** USD per 1 million input/output tokens, unless noted.
**Basis:** the app stores public list-price assumptions, not negotiated rates or invoices.

> This audit found current catalogue issues. No application catalogue values were changed in this documentation pass. Estimates should be treated as illustrative until the OpenAI rows and context-dependent rates below are reviewed.

## Full application catalogue cross-check

Values in the “App rate” column are what `ModelCatalogueSeeder` currently seeds. Rates in the official-source column describe what was verified on 2026-12-27. An exact API ID is not inferred when the provider page does not make it clear.

| Provider | Seeded ID / displayed model | App standard input/output | Current official check |
|---|---|---:|---|
| OpenAI | `gpt-6-astra` / GPT-6 Astra | $10 / $50 | **Mismatch:** current official ID is `gpt-6.3-astra`, standard $8 / $40. App cache and batch values also differ from the current page. |
| OpenAI | `gpt-6.1-sol` / GPT-6.1 Sol | $2 / $10 | **ID mismatch:** official current ID is `gpt-6.2-sol`; standard price matches. |
| OpenAI | `gpt-6-luna` / GPT-6 Luna | $0.10 / $0.50 | ID and standard price match. |
| Anthropic | `claude-opus-5-6` / Claude Opus 5.6 | $4 / $20 | Standard price matches. App models five-minute cache write $5, cache hit $0.20, batch $2 / $10. |
| Anthropic | `claude-sonnet-5-6` / Claude Sonnet 5.6 | $2 / $10 | Standard price matches. App models five-minute cache write $2.50, cache hit $0.10, batch $1 / $5. |
| Anthropic | `claude-haiku-5-5` / Claude Haiku 5.5 | $0.10 / $0.50 | Matches only for prompts up to 100k input tokens; above that official base rate is $0.50 / $2.50. App does not select the higher tier. |
| Google | `gemini-4-carbon` / Gemini 4 Carbon | $4 / $20 | Standard price matches. Google documents implicit cached input and a separate storage rate; app disables caching for this row. |
| Google | `gemini-3.1-pro-preview` / Gemini 3.1 Pro Preview | $2 / $12 | Matches up to 200k prompt tokens; above 200k official rate is $4 / $18. App does not select that tier. Batch app rate is $1 / $6. |
| Google | `gemini-3.1-flash-lite` / Gemini 3.1 Flash-Lite | $0.25 / $1.50 | Text standard rate matches. Audio input has a separate rate and is outside the app's text-only token estimate. Batch app rate is $0.125 / $0.75. |
| Mistral | `mistral-large-4` / Mistral Large 4 | $0.70 / $2.10 | Standard and cached input rates match the pricing page ($0.07 cached input). App batch rate is $0.35 / $1.05. |
| Mistral | `mistral-small-4` / Mistral Small 4 | $0.15 / $0.60 | Standard price matches. App batch rate is $0.075 / $0.30. |
| Mistral | `ministral-3-3b` / Ministral 3 3B | $0.10 / $0.10 | Display family and rates match; verify exact API model ID against the provider model endpoint before using it for live routing. |
| DeepSeek | `deepseek-v4-pro` / DeepSeek V4 Pro | $1.32 / $3.96 | Peak rate matches; current provider version is DeepSeek-V4-Pro-0813. App stores the peak rate and cached-input price. |
| DeepSeek | `deepseek-flash` / DeepSeek V4.1 Flash | $0.30 / $1.20 | Peak rate matches; current provider version is DeepSeek-V4.1-Flash-1214. `deepseek-flash` is the documented call name. |
| Groq | `openai/gpt-oss-120b` / GPT OSS 120B (Groq) | $0.33 / $0.71 | ID and standard price match. App cache-hit rate is $0.17. |
| Groq | `openai/gpt-oss-20b` / GPT OSS 20B (Groq) | $0.17 / $0.36 | ID and standard price match. App cache-hit rate is $0.09. |

The OpenAI current standard page lists GPT-6.3 Astra at $8/$40, GPT-6.2 Sol at $2/$10, GPT-6.1 Terra at $1/$5, and GPT-6 Luna at $0.10/$0.50. It also lists distinct cached-input, cache-write-duration, and batch rates. The app's Astra row is not a matching current model/rate. The Sol app ID is stale even though its standard price matches. Do not silently map or rename these rows; the owner must decide whether to correct the seeded catalogue and verify client/report compatibility.

## Provider sources checked 2026-12-27

- [OpenAI model catalogue](https://developers.openai.com/api/docs/models) and [pricing](https://developers.openai.com/api/docs/pricing): model IDs, standard, cached, cache-write-duration, and batch rates. Above 272k input tokens, Long rates can apply; the app does not model that tier.
- [Anthropic pricing](https://platform.claude.com/docs/en/about-claude/pricing): standard and five-minute cache-write/read rates. One-hour cache writes are not represented. Haiku has an input-length threshold not represented in the app.
- [Google Gemini pricing](https://ai.google.dev/gemini-api/docs/pricing): standard and batch rates, cached-input and storage charges. The app leaves Google caching out and does not model Pro's >200k token tier.
- [Mistral pricing](https://docs.mistral.ai/inference/pricing): standard, cached input, and batch options. Values above were checked against the listed model family rates.
- [DeepSeek models and pricing](https://api-docs.deepseek.com/quick_start/pricing/): peak/off-peak, cache hit, model versions and API call names. The app uses peak rates because it has no time-of-day price selection.
- [Groq supported models and pricing](https://console.groq.com/docs/models): hosted GPT OSS IDs and standard rates. The app treats cache writes as standard input and assumes cache hits only on the repeated-prefix portion.

## Optimization assumptions and limits

- Anthropic, Google, Mistral, and OpenAI batch percentages/prices are represented only where the model row has batch support and both batch token prices. Provider eligibility and processing semantics can change.
- The engine assumes a 95% hit / 5% write-or-miss split for the user-entered repeated-prefix share. Cache eligibility, expiration, minimum prefix, storage duration, and provider-specific cache matching are not measured.
- OpenAI's current cache-write prices distinguish 30-minute and 12-hour writes; the app stores one write rate and cannot represent both. For the mismatched Astra row, the app's cached and batch rates need review with the ID and standard rate.
- A flat 20% committed-capacity reduction is an app scenario assumption, not a provider offer. Real minimum spend, duration, region, and discounts differ.
- Token distributions, tools, taxes, retries, failed calls, regional fees, audio, and customer contracts are not included. Prices are dated public list-price inputs, not invoice predictions.
