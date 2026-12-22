# Meterline

### LLM Cost Intelligence & Optimization Platform

Meterline helps engineering teams understand, estimate, and optimize their
Large Language Model (LLM) spending.

As applications increasingly rely on multiple LLM providers and models,
choosing the right model for each workload becomes an important engineering
and cost decision.

Meterline provides a workload-based cost estimation engine that calculates
monthly LLM spend and identifies potential savings through model routing,
prompt caching, batch processing, and committed-capacity discounts.

---

## Problem

LLM costs are not determined by request volume alone.

They depend on several factors:

- Model provider and pricing.
- Input and output token consumption.
- Monthly request volume.
- Repeated prompt prefixes.
- Batch-processing eligibility.
- Workload quality requirements.
- Model selection and traffic distribution.

Teams often lack a straightforward way to estimate these costs or compare
optimization strategies before implementing them.

Meterline aims to make these decisions measurable and understandable.

---

## Current Features

### 1. Model Catalogue

- Model catalogue backed by MySQL.
- Models across multiple providers.
- Provider-specific input and output token pricing.
- Model quality tiers: Frontier, Balanced, and Economy.
- Prompt-caching and batch-processing capability metadata.
- Pricing metadata and source references.

### 2. Workload-Based Cost Estimation

Users can define workloads using:

- Selected LLM model.
- Monthly request volume.
- Average input tokens per request.
- Average output tokens per request.
- Task type.
- Quality requirement.
- Repeated-prefix percentage.
- Batch-eligible percentage.

The backend calculates estimated monthly input, output, and total costs.

### 3. Model Routing

A workload can distribute traffic across multiple models.

For example:

- 70% of traffic to one model.
- 30% of traffic to another model.

Meterline calculates the resulting cost and compares it with the original
single-model baseline.

### 4. Cost Optimization

The cost engine models several optimization strategies:

- Model routing.
- Prompt caching.
- Batch processing.
- Committed-capacity discounts.

Savings are calculated separately so that the contribution of each
optimization can be understood.

### 5. Alternative Model Recommendations

The engine identifies alternative models based on the selected quality
requirement and estimated monthly cost.

Quality tiers are catalogue heuristics, not guarantees of equivalent
performance. Teams should validate alternatives against their own workloads.

---

## Technology Stack

### Backend

- Java 25
- Spring Boot 4.2.1
- Maven
- Spring Data JPA
- Hibernate
- MySQL 9.7

### Frontend

- React
- TypeScript

The frontend is planned as a separate application and is not yet part of the
current backend milestone.

---

## Architecture

The backend follows a layered architecture:

```text
Client
  |
  v
REST Controllers
  |
  v
Service Layer
  |
  +---- Cost Estimation Engine
  |
  +---- Model Catalogue Service
  |
  v
Repositories
  |
  v
MySQL Database