# Pheme Hedgebookspx

Pheme is an open-source project aimed at building a community-driven alternative to HedgeSpx for exploring prediction markets. The goal is to collect, normalize, and surface market information from providers such as Kalshi and Polymarket in a simple backend that can power search, discovery, and research workflows.

## Overview

This repository currently contains the initial backend foundation for a prediction-market explorer. It includes:

- Spring Boot services for market and company data
- JPA entities and repositories for storing structured market information
- provider integrations for Kalshi and Polymarket
- utility code for importing company datasets such as the S&P 500 list

The project is still early in development, but the architecture is intended to support a future web experience around event discovery, market comparison, and relationship-based research.

## Tech Stack

- Java 17
- Spring Boot 3.5
- Spring Web
- Spring WebFlux
- Spring Data JPA
- PostgreSQL
- Lombok
- OpenCSV

## Project Structure

- [src/main/java/com/pheme](src/main/java/com/pheme) contains the application entrypoint, services, controllers, entities, repositories, and provider integrations.
- [src/main/resources](src/main/resources) contains configuration and application resources.
- [src/main/resources/data](src/main/resources/data) includes sample data files such as the S&P 500 CSV import source.

## Getting Started

### Prerequisites

- Java 17 or newer
- Maven
- PostgreSQL running locally

### Configuration

The application expects a PostgreSQL database named `pheme` by default. Update the datasource settings in [src/main/resources/application.yml](src/main/resources/application.yml) with your local database credentials.

Example:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/pheme
    username: postgres
    password: your_password
```

### Run the application

From the project root, run:

```bash
mvn spring-boot:run
```

## Current Status

This repository is a work in progress. The core domain model and integration scaffolding are present, but the API surface and user-facing experience are still being built out.

## Roadmap

Planned work includes:

- completing the Kalshi and Polymarket data ingestion flow
- expanding the event and market model layer
- building searchable API endpoints
- adding richer company and relationship data
- improving documentation and deployment support

