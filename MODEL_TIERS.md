# Model quality tiers

**Catalogue and source assessment:** 2026-12-27

Tiers are starting heuristics for planning; they are not universal benchmark rankings, guaranteed task success, or claims of model equivalence. Provider descriptions inform the initial placements below. The cost engine enforces tier eligibility, while users should validate candidates on their own prompts.

The seeded catalogue includes OpenAI model identifiers that do not match the current official model page (`gpt-6-astra` and `gpt-6.1-sol`). Treat those OpenAI tier placements as provisional until the catalogue IDs are reconciled. See [PRICING_SOURCES.md](PRICING_SOURCES.md) for the provider audit. This tier map is not a benchmark result.

## Task-oriented starting map

| Task type | Frontier starting point | Balanced starting point | Economy starting point | Evidence and limitations |
|---|---|---|---|---|
| Chat | GPT-6 Astra; Claude Opus 5.6 | GPT-6.1 Sol; Claude Sonnet 5.6; Gemini 3.1 Pro Preview; Mistral Small 4 | GPT-6 Luna; Claude Haiku 5.5; Gemini 3.1 Flash-Lite | Provider model pages describe capability/latency targets, not a cross-provider chat equivalence test. |
| Classification / extraction | GPT-6 Astra; Claude Opus 5.6 | GPT-6.1 Sol; Claude Sonnet 5.6 | GPT-6 Luna; Claude Haiku 5.5; Gemini 3.1 Flash-Lite; Ministral 3 3B | Haiku is explicitly positioned for high-volume classification/extraction; Flash-Lite for high-volume and simple data processing. Validate schema accuracy and exception handling. |
| Summarisation | GPT-6 Astra; Claude Opus 5.6 | GPT-6.1 Sol; Claude Sonnet 5.6; Gemini 3.1 Pro Preview | GPT-6 Luna; Claude Haiku 5.5; Gemini 3.1 Flash-Lite | No model is assigned as universally sufficient. Evaluate factual retention, length control, and citations on representative documents. |
| Code generation | GPT-6 Astra; Claude Opus 5.6; Mistral Large 4; DeepSeek V4 Pro; GPT OSS 120B | GPT-6.1 Sol; Claude Sonnet 5.6; Gemini 3.1 Pro Preview | GPT-6 Luna; GPT OSS 20B | Provider model pages describe coding use cases; Groq exposes public model-card benchmark figures. Benchmark results vary by harness and do not establish equivalence. |
| RAG question answering | GPT-6 Astra; Claude Opus 5.6 | GPT-6.1 Sol; Claude Sonnet 5.6; Gemini 3.1 Pro Preview | GPT-6 Luna; Claude Haiku 5.5; Gemini 3.1 Flash-Lite | Retrieval quality is outside this model tier. Measure grounded correctness, abstention, citation accuracy, and answer cost together. |
| Multi-step agentic work | GPT-6 Astra; Claude Opus 5.6; DeepSeek V4 Pro; GPT OSS 120B | GPT-6.1 Sol; Claude Sonnet 5.6; Gemini 3.1 Pro Preview | Economy models only after workload-specific evaluation | Provider descriptions mention reasoning/tool use, but agent success is tool- and harness-dependent. Keep frontier as the initial constraint for high-impact workflows. |

## Public product documentation used

- [OpenAI model documentation](https://developers.openai.com/api/docs/models): model descriptions, supported features, and API model IDs.
- [Claude model documentation](https://platform.claude.com/docs/en/about-claude/models/overview): model descriptions and platform capability information.
- [Gemini model catalogue](https://ai.google.dev/gemini-api/docs/models): model IDs and provider descriptions.
- [Mistral model catalogue](https://docs.mistral.ai/getting-started/models/): supported model families and intended use.
- [DeepSeek API models and pricing](https://api-docs.deepseek.com/quick_start/pricing/): API model IDs and modes.
- [Groq supported models](https://console.groq.com/docs/models): model IDs and hosted model details.
- [Groq GPT OSS 20B model card](https://console.groq.com/docs/model/openai/gpt-oss-20b): provider-published benchmark figures for that hosted model.
- [Groq GPT OSS 120B model card](https://console.groq.com/docs/model/openai/gpt-oss-120b): provider-published benchmark figures for that hosted model.

These are provider descriptions and provider-published benchmark data, not an independent, same-harness leaderboard across every model and task. A cheaper model is not automatically a better recommendation if it increases retries, failures, or review work.

## Evaluation policy

Before adopting a downgrade, use representative prompts and fixed scoring rules. Track task success, factual/structured-output correctness, latency, retries, human correction, and cost per successful task. Re-run evaluations when model versions, prompts, tokenizers, context thresholds, or pricing change.
