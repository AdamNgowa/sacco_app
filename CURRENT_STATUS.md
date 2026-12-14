# CURRENT STATUS

**Last updated:** 2026-12-12
**Active phase:** Phase 1, Foundations (Pass 1 done, Pass 2 nearly done)

> This file is dynamic. Add, remove or reorder tasks as we learn. A task that ends with DONE is finished and verified. A task without it is not done yet. Verify against the real source files, never against memory.
> This file covers Phase 0 and Phase 1 only. When a phase is finished, keep a copy of its status and start a new section for the next phase.

---

## Environment snapshot (verified from logs)

| Item | Value |
|---|---|
| Java | 21.0.13 (Microsoft OpenJDK), `JAVA_HOME` points to it |
| Spring Boot | 4.1.2 |
| Build tool | Maven (wrapper, Maven 3.10.1) |
| Database | PostgreSQL 17 in Docker, host port **5433** (container port 5432) |
| Migrations | Flyway 12.4, baseline `V1` applied |
| ORM | Hibernate 7.4 via Spring Data JPA |
| Profiles | `dev` (reads repo-root `.env`), `test`, `prod`. **No default**: always chosen explicitly |
| API docs | springdoc 3.x, Swagger UI on in dev/test, off in prod |
| Formatting | Spotless (google-java-format, AOSP style), checked in `verify` |
| Tests | JUnit 5, AssertJ, MockMvc, Testcontainers (`postgres:17`) |
| CI | GitHub Actions: build and tests, secret scan (gitleaks) |
| Local checks | `.githooks/pre-commit` runs gitleaks on staged changes |
| License | All rights reserved (decided 2026-12) |
| Repo | github.com/AdamNgowa/sacco_app, branch `main` |

---

## Phase 0: Domain and Architecture

Phase 0 is done in slices, not all at once. Slice A is needed before Phase 2 (0.1, 0.2, 0.5, 0.7, 0.8). The money rules (0.3, 0.4) are needed just before Phases 4 and 7.

- 0.1 SACCO glossary (member, shares, deposits, guarantor, arrears, dividend, rebate)
- 0.2 Roles and permissions list
- 0.3 Business rules written down
  - 0.3.1 Loan limit formula
  - 0.3.2 Guarantor locking rules
  - 0.3.3 Repayment allocation order
  - 0.3.4 Interest methods and penalties
- 0.4 Draft chart of accounts for the ledger
- 0.5 Module map and dependency rules
- 0.6 First ADRs in `docs/adr/` (modular monolith, Flyway, immutable ledger, `PaymentGateway` port)
- 0.7 Module package layout (`identity`, `member`, `ledger`, ...), moved here from Phase 1 because it needs the module map
- 0.8 Architecture test (ArchUnit) enforcing module boundaries, moved here from Phase 1

---

## Phase 1: Foundations

### 1.1 Environment setup
- 1.1.1 Java 21 installed and `JAVA_HOME` set — DONE
- 1.1.2 IntelliJ project SDK set to 21 — DONE
- 1.1.3 Docker Desktop running — DONE

### 1.2 Repository
- 1.2.1 `git init`, `.gitignore`, `.env.example` before the first commit — DONE
- 1.2.2 `.env` verified as ignored (`git check-ignore`) — DONE
- 1.2.3 Staged files checked for the password before the first commit — DONE
- 1.2.4 First commit and push to GitHub — DONE
- 1.2.5 `PROJECT_CHARTER.md` committed — DONE
- 1.2.6 `CURRENT_STATUS.md` committed — DONE
- 1.2.7 README with disclaimer, run instructions and license choice — DONE

### 1.3 Backend skeleton (Pass 1)
- 1.3.1 Project generated with Spring Initializr and builds on Java 21 — DONE
- 1.3.2 PostgreSQL in Docker Compose with healthcheck, pinned version — DONE
- 1.3.3 Flyway wired in, baseline migration `V1` applied — DONE
- 1.3.4 `dev` profile, `ddl-auto=validate`, `open-in-view=false` — DONE
- 1.3.5 One source of truth for the DB password (`.env` imported by Spring) — DONE
- 1.3.6 App starts from IntelliJ and from `mvnw spring-boot:run` — DONE
- 1.3.7 `/actuator/health` returns `UP` in the browser — DONE

### 1.4 Test infrastructure (Pass 2)
- 1.4.1 Testcontainers dependencies (PostgreSQL) — DONE
- 1.4.2 Shared integration test base class (one context, one container) — DONE
- 1.4.3 Default `contextLoads` test replaced by a Testcontainers-based test — DONE
- 1.4.4 Test profile configuration (`src/test/resources`) — DONE
- 1.4.5 First meaningful test: Flyway migration applies on a clean database — DONE

### 1.5 Error handling (Pass 2)
- 1.5.1 Standard error response shape (`ProblemDetail` with `code` and `fieldErrors`) — DONE
- 1.5.2 Global exception handler (catch-all, no internal details leaked) — DONE
- 1.5.3 Handler for validation errors — DONE
- 1.5.4 Handler tests asserting status code and JSON body — DONE

### 1.6 CI and secret scanning (Pass 2)
- 1.6.1 GitHub Actions workflow: build and test on every push — DONE
- 1.6.2 Testcontainers tests run in CI — DONE
- 1.6.3 Secret scanning in CI — DONE
- 1.6.4 Local secret scanning as a pre-commit hook — DONE
- 1.6.5 Upgrade `actions/setup-java` from v4 to v5 — DONE

### 1.7 Structure and quality (Pass 2)
- 1.7.1 OpenAPI / Swagger UI — DONE
- 1.7.2 `test` and `prod` profiles — DONE
- 1.7.3 Formatting (Spotless) — DONE
- 1.7.4 `.gitattributes` for line endings — DONE

### 1.8 Frontend skeleton
- 1.8.1 React + TypeScript project with Vite - DONE
- 1.8.2 TailwindCSS - DONE
- 1.8.3 Shared API client - DONE
- 1.8.4 Health check page calling the backend - DONE
- 1.8.5 CORS configuration for local development - DONE
- 1.8.6 CI job for the frontend (lint and build)

### 1.9 Phase 1 deliverable
- 1.9.1 Green CI on a properly structured, mostly empty project
- 1.9.2 `FOLDER_STRUCTURE.md` updated and verified against the source

---

## NEXT STEP

1.8 Frontend skeleton (check Node and npm first)

---

## Open notes

- **Profiles:** never chosen by a file. Dev: type `dev` in IntelliJ's Active profiles, or `./mvnw spring-boot:run "-Dspring-boot.run.profiles=dev"`. Prod: `SPRING_PROFILES_ACTIVE=prod`.
- **New clone setup:** run `git config core.hooksPath .githooks` once and install `gitleaks`.
- **Before committing:** run `./mvnw spotless:apply` in `backend/`. CI fails on unformatted code.
- **Docker:** if many integration tests error with "ApplicationContext failure threshold exceeded", check Docker Desktop is running (`docker ps`).
- When `.env` is missing, Spring sends the literal text `${POSTGRES_PASSWORD}` as the password, so it shows up as a database authentication error. Startup validation (Phase 2) should give a clear message.
- Port 5433 is used on the host because Windows blocked 5432 on this machine.
- `backend/mvnw` must stay executable in Git (mode `100755`), or CI on Linux fails. A newly added script needs `git update-index --chmod=+x`.
- **Phase 2 (Security):** Swagger paths must be permitted in dev only, and CORS must be set inside the security filter chain.
- **Phase 15:** verify at runtime that Swagger is off in prod. Today only the properties file is tested.
- **Deferred:** Checkstyle and static analysis, until there is enough code to know which rules matter.
- Test runs print a Mockito "self-attaching" warning. Harmless for now.