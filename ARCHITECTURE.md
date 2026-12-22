# Meterwise Architecture

## Backend
- Language: Java 25
- Framework: Spring Boot 4.2.1
- Build Tool: Maven
- Database: MySQL
- Persistence: Spring Data JPA
- API Style: REST

## Package Responsibilities

- config: Application configuration
- controller: REST API endpoints
- dto: Request and response objects
- entity: Database entities
- enums: Controlled domain values
- exception: Centralised exception handling
- repository: Database operations
- service: Business logic
- service.impl: Service implementations

## Architecture Principles

- Separation of concerns
- Dependency injection
- DTO-based API communication
- Validation at API boundaries
- Business logic independent of controllers
- Testable services