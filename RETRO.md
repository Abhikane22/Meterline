# Retrospective — factual notes and owner confirmation

## Hardest bug and debugging process

Verified candidate incident: after the Vercel routing change was merged, the deployed `/api/v1/models` and a direct report URL had returned Vercel 404s because the production deployment did not include/discover the rewrite configuration. The routing file was added in a dedicated PR, and the later production check confirmed the API proxy, backend JSON 404, and SPA report response. **[PERSONAL INPUT REQUIRED]** Confirm whether this was your hardest bug; describe your own debugging steps and what made it hardest.

## A decision changed and why

Verified project decision: Gemini remains disabled in production because there is no persisted daily spend ledger or enforced $5/day cap. This protects against uncontrolled provider spend but leaves AI intake unavailable in production; manual intake remains available. The record does not prove an earlier opposite decision or your personal reasoning. **[PERSONAL INPUT REQUIRED]** Add the actual decision change and evidence if there was one.

## Prompt evolution

Current source evidence: the workload-intake prompt treats user text as untrusted data, JSON-encodes the description, asks for explicit/inferred/missing provenance, and requires missing numeric fields to remain null. Java independently validates the structured response. Tests cover malformed JSON, out-of-range values, missing/incorrect provenance, and provider failures.

**[PERSONAL INPUT REQUIRED]** Add actual earlier prompt versions and observed failure cases if you remember or recorded them. No prompt experiment history or measured quality change exists in the repository.

## AI coding tools

Verified in this final workflow: Codex was used to inspect source, Git history, tests, documentation, live-check evidence, and provider sources; proposed documentation was checked against repository code, local test commands, and official provider pages. One concrete issue caught in this review was the mismatch between the seeded OpenAI IDs/rates and the current official model catalogue. This documents this workflow only, not every tool used during the assignment. **[PERSONAL INPUT REQUIRED]** Add your own account of tool use and any concrete mistake you caught during earlier work.

## Self-rating

Suggested ratings below are placeholders for confirmation, not claims about your self-assessment:

| Dimension | Suggested rating | Owner confirmation |
|---|---:|---|
| Problem solving | 3/5 | [PERSONAL INPUT REQUIRED] |
| Technical implementation | 3/5 | [PERSONAL INPUT REQUIRED] |
| Product judgment | 3/5 | [PERSONAL INPUT REQUIRED] |
| Testing and reliability | 3/5 | [PERSONAL INPUT REQUIRED] |
| Communication and documentation | 3/5 | [PERSONAL INPUT REQUIRED] |
