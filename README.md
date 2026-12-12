# SACCO Platform

A SACCO (Savings and Credit Cooperative) management platform: members, savings,
shares, loans, guarantors, M-Pesa payments, dividends and reporting.

It is built as a modular monolith with Java 21 and Spring Boot. A React and
TypeScript frontend will follow.

> **Status:** Phase 1 (foundations). See `CURRENT_STATUS.md` for what is done
> and what is next.

## Disclaimer

This is a portfolio project built to production-quality engineering standards.
It has not had an independent security audit, legal review or SASRA regulatory
approval, and it must not be used with real members' money or data.

## Tech stack

- Backend: Java 21, Spring Boot 4, Spring Data JPA, PostgreSQL 17, Flyway, Maven
- Tests: JUnit 5, AssertJ, MockMvc, Testcontainers (real PostgreSQL, never H2)
- CI: GitHub Actions (build, tests and secret scanning on every push)
- Frontend (planned): React, TypeScript, TailwindCSS

## Prerequisites

- Java 21
- Docker Desktop, running
- [gitleaks](https://github.com/gitleaks/gitleaks), used by the pre-commit hook

## Run locally

1. Clone the repository and open it.

   ```
   git clone https://github.com/AdamNgowa/sacco_app.git
   ```

2. Copy `.env.example` to `.env` in the repository root and fill in the values.
   The `.env` file is ignored by Git and must never be committed.

3. Enable the commit hook once per clone. It scans staged changes for secrets
   and refuses the commit if it finds one.

   ```
   git config core.hooksPath .githooks
   ```

4. Start the database. PostgreSQL listens on host port 5433.

   ```
   docker compose up -d
   ```

5. Start the backend with the `dev` profile.

   ```
   cd backend
   ./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"
   ```

   In IntelliJ, type `dev` in the **Active profiles** box of the run
   configuration instead.

6. Check that it works:
    - Health: http://localhost:8080/actuator/health (should report `UP`)
    - API docs, dev only: http://localhost:8080/swagger-ui.html

No profile is chosen by default, on purpose. Starting without one fails with a
datasource error, so a misconfigured server cannot quietly run with development
settings. In production, set `SPRING_PROFILES_ACTIVE=prod`. API documentation is
switched off in that profile.

## Tests and code style
****
Run these from the `backend/` folder.

- `./mvnw verify` builds the project and runs every test. Integration tests use
  Testcontainers, so Docker must be running.
- `./mvnw spotless:apply` formats the code. CI fails on unformatted code.

## Project documents

- `PROJECT_CHARTER.md`: goals, engineering standards and roadmap
- `CURRENT_STATUS.md`: current progress and next steps
- `FOLDER_STRUCTURE.md`: repository layout

## License

Copyright (c) 2026 Adam Masha. All rights reserved.

The source code is published for viewing and evaluation only. No permission is
granted to copy, modify, distribute or use it, in whole or in part, without
written permission from the author.****