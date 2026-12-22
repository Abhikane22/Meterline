# Model Quality Tiers

**Initial catalogue assessment:** 2026-12-22

These tiers are product-level starting assumptions, not universal benchmark rankings. Actual suitability depends on task, prompt, latency requirements, and evaluation results.

## FRONTIER

Models intended for demanding reasoning, complex coding, and agentic workloads.

- OpenAI GPT-6 Astra
- Anthropic Claude Opus 5.6
- Google Gemini 4 Carbon
- Mistral Large 4
- DeepSeek V4 Pro
- Groq GPT OSS 120B

## BALANCED

Models intended for general-purpose workloads where strong quality and cost efficiency both matter.

- OpenAI GPT-6.1 Sol
- Anthropic Claude Sonnet 5.6
- Google Gemini 3.1 Pro Preview
- Mistral Small 4

## ECONOMY

Models intended for classification, extraction, routing, simple summarization, and other lower-complexity tasks.

- OpenAI GPT-6 Luna
- Anthropic Claude Haiku 5.5
- Google Gemini 3.1 Flash-Lite
- Mistral Ministral 3 3B
- DeepSeek V4.1 Flash
- Groq GPT OSS 20B

## Assignment of tiers

Tier assignment is an initial heuristic, not a claim that every model in a tier performs equally.

The optimizer must use task-specific quality constraints:
- Classification and extraction can often use economy models.
- Summarization and ordinary chat may use balanced models.
- Complex code generation and multi-step agentic tasks should initially retain frontier models unless evaluation evidence supports a downgrade.

## Evaluation policy

Before recommending a downgrade in production, compare candidate models on representative prompts and measure:
- Task success rate.
- Output correctness.
- Structured-output validity.
- Latency.
- Cost per successful task.

A cheaper model is not automatically a better recommendation if it causes more retries, failures, or human correction.
