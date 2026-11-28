# CURRENT STATUS

**Last updated:** 2026-11-26
**Active phase:** Phase 1, Foundations (Pass 1 mostly done, Pass 2 starting)

> This file is dynamic. Add, remove or reorder tasks as we learn. Mark a task `[x]` and add **DONE** when it is finished and verified. Verify against the real source files, never against memory.

**Legend:** `[x]` done and verified, `[~]` started or needs verification, `[ ]` not started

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
| Config | `dev` profile reads the repo-root `.env` (single source of truth) |
| Repo | github.com/AdamNgowa/sacco_app, branch `main` |

---

## Progress overview

| Phase | Name | State |
|---|---|---|
| 0 | Domain and Architecture | not started |
| 1 | Foundations | **in progress** |
| 2 | Identity and Security | not started |
| 3 | Member Management | not started |
| 4 | The Ledger | not started |
| 5 | Savings and Shares | not started |
| 6 | M-Pesa Integration | not started |
| 7 | Loans | not started |
| 8 | Scheduled Jobs | not started |
| 9 | Dividends and Year-End | not started |
| 10 | Reporting | not started |
| 11 | Notifications | not started |
| 12 | Frontend Polish and Accessibility | not started |
| 13 | Service Extraction | not started |
| 14 | Observability | not started |
| 15 | Deployment | not started |
| 16 | Production Hardening | not started |
| 17 | Optional Advanced Work | not started |

---

## Phase 0: Domain and Architecture

- [ ] 0.1 SACCO glossary (member, shares, deposits, guarantor, arrears, dividend, rebate)
- [ ] 0.2 Roles and permissions list
- [ ] 0.3 Business rules written down
    - [ ] 0.3.1 Loan limit formula
    - [ ] 0.3.2 Guarantor locking rules
    - [ ] 0.3.3 Repayment allocation order
    - [ ] 0.3.4 Interest methods and penalties
- [ ] 0.4 Draft chart of accounts for the ledger
- [ ] 0.5 Module map and dependency rules
- [ ] 0.6 First ADRs in `docs/adr/` (modular monolith, Flyway, immutable ledger, `PaymentGateway` port)

---

## Phase 1: Foundations

### 1.1 Environment setup
- [x] 1.1.1 Java 21 installed and `JAVA_HOME` set, **DONE**
- [x] 1.1.2 IntelliJ project SDK set to 21, **DONE**
- [x] 1.1.3 Docker Desktop running, **DONE**

### 1.2 Repository
- [x] 1.2.1 `git init`, `.gitignore`, `.env.example` before the first commit, **DONE**
- [x] 1.2.2 `.env` verified as ignored (`git check-ignore`), **DONE**
- [x] 1.2.3 Staged files checked for the password before the first commit, **DONE**
- [x] 1.2.4 First commit and push to GitHub, **DONE**
- [~] 1.2.5 `PROJECT_CHARTER.md` committed (confirm with `git log --oneline`)
- [ ] 1.2.6 `CURRENT_STATUS.md` committed
- [ ] 1.2.7 README with disclaimer, run instructions and license choice

### 1.3 Backend skeleton (Pass 1)
- [x] 1.3.1 Project generated with Spring Initializr and builds on Java 21, **DONE**
- [x] 1.3.2 PostgreSQL in Docker Compose with healthcheck, pinned version, **DONE**
- [x] 1.3.3 Flyway wired in, baseline migration `V1` applied, **DONE**
- [x] 1.3.4 `dev` profile, `ddl-auto=validate`, `open-in-view=false`, **DONE**
- [x] 1.3.5 One source of truth for the DB password (`.env` imported by Spring), **DONE**
- [x] 1.3.6 App starts from IntelliJ and from `mvnw spring-boot:run`, **DONE**
- [~] 1.3.7 `/actuator/health` returns `UP` in the browser (confirm)

### 1.4 Test infrastructure (Pass 2)
- [ ] 1.4.1 Add Testcontainers dependencies (PostgreSQL)
- [ ] 1.4.2 Shared integration test base class (one context, one container)
- [ ] 1.4.3 Replace the default `contextLoads` test so it runs on a Testcontainers database
- [ ] 1.4.4 Test profile configuration (`src/test/resources`)
- [ ] 1.4.5 First meaningful test: Flyway migration applies on a clean database

### 1.5 Error handling (Pass 2)
- [ ] 1.5.1 Standard error response shape (status, code, message, field errors, timestamp)
- [ ] 1.5.2 Global exception handler
- [ ] 1.5.3 Handler for validation errors
- [ ] 1.5.4 Handler test asserting status code and JSON body for each exception

### 1.6 CI and secret scanning (Pass 2)
- [ ] 1.6.1 GitHub Actions workflow: build and test on every push
- [ ] 1.6.2 Testcontainers tests run in CI
- [ ] 1.6.3 Secret scanning in CI
- [ ] 1.6.4 Local secret scanning (git hook)

### 1.7 Structure and quality (Pass 2)
- [ ] 1.7.1 Module package layout (`identity`, `member`, `ledger`, ...)
- [ ] 1.7.2 Architecture test (ArchUnit) enforcing module boundaries
- [ ] 1.7.3 OpenAPI / Swagger UI
- [ ] 1.7.4 `test` and `prod` profiles
- [ ] 1.7.5 Formatting and linting
- [ ] 1.7.6 `.gitattributes` for line endings (removes the LF/CRLF warnings)

### 1.8 Frontend skeleton
- [ ] 1.8.1 React + TypeScript project with Vite
- [ ] 1.8.2 TailwindCSS
- [ ] 1.8.3 Shared API client
- [ ] 1.8.4 Health check page calling the backend
- [ ] 1.8.5 CORS configuration for local development

### 1.9 Phase 1 deliverable
- [ ] 1.9.1 Green CI on a properly structured, mostly empty project
- [ ] 1.9.2 `FOLDER_STRUCTURE.md` generated and verified against the source

---

## Phase 2: Identity and Security

- [ ] 2.1 Pass 1: users, registration, login, BCrypt, JWT, roles, stateless security
- [ ] 2.2 Pass 2: refresh tokens, lockout, password reset, email verification, audit log
- [ ] 2.3 Pass 2: explicit `authenticated()` rules before wildcard `permitAll`
- [ ] 2.4 Pass 2: startup validation of secrets (`JWT_SECRET`, DB password present)
- [ ] 2.5 Pass 3: rate limiting, secret rotation procedure
- [ ] 2.6 Frontend: login, register, session restore, protected routes, 401 handling

## Phase 3: Member Management

- [ ] 3.1 Pass 1: member profile, member number, KYC, next of kin
- [ ] 3.2 Pass 2: application and approval workflow, status lifecycle, documents
- [ ] 3.3 Pass 3: duplicate detection, consent records
- [ ] 3.4 Frontend: application form, staff approval queue

## Phase 4: The Ledger

- [ ] 4.1 Pass 1: chart of accounts, journal entries, balanced debits and credits
- [ ] 4.2 Pass 2: immutability and reversals, constraints, idempotency, optimistic locking
- [ ] 4.3 Pass 2: posting API, trial balance, statements
- [ ] 4.4 Pass 3: period closing, reconciliation tooling
- [ ] 4.5 Frontend: chart of accounts, journal viewer, trial balance

## Phase 5: Savings and Shares

- [ ] 5.1 Pass 1: products, teller deposit and withdrawal, derived balances
- [ ] 5.2 Pass 2: product rules, reversals, statements, concurrency tests
- [ ] 5.3 Pass 3: standing orders, bulk payroll deposits
- [ ] 5.4 Frontend: member dashboard, teller console

## Phase 6: M-Pesa Integration

- [ ] 6.1 Pass 1: `PaymentGateway` interface and fake implementation
- [ ] 6.2 Pass 2: callback inbox, idempotent processing, payment state machine
- [ ] 6.3 Pass 2: reconciliation job
- [ ] 6.4 Pass 3: real Daraja sandbox adapter, callback validation, retries
- [ ] 6.5 Frontend: M-Pesa deposit flow, reconciliation screen

## Phase 7: Loans

- [ ] 7.1 Pass 1: products, applications, flat-interest schedule
- [ ] 7.2 Pass 2: loan limits, guarantors, approval workflow
- [ ] 7.3 Pass 2: reducing balance, allocation order, arrears and classification
- [ ] 7.4 Pass 3: restructuring, top-ups, write-offs
- [ ] 7.5 Frontend: application wizard, approvals, repayment schedule

## Phase 8: Scheduled Jobs

- [ ] 8.1 Pass 1: interest accrual, penalties, reminders
- [ ] 8.2 Pass 2: idempotent jobs, run history, ShedLock
- [ ] 8.3 Pass 3: monitoring, replay of missed days
- [ ] 8.4 Frontend: job-run history

## Phase 9: Dividends and Year-End

- [ ] 9.1 Pass 1: basic interest and dividend calculation
- [ ] 9.2 Pass 2: pro-rata, approval, ledger posting, financial year close
- [ ] 9.3 Pass 3: bulk M-Pesa payout
- [ ] 9.4 Frontend: preview, approval, member statement

## Phase 10: Reporting

- [ ] 10.1 Pass 1: PDF and CSV member statements
- [ ] 10.2 Pass 2: financial and portfolio reports, SASRA-style returns
- [ ] 10.3 Pass 3: asynchronous report generation
- [ ] 10.4 Frontend: report center

## Phase 11: Notifications

- [ ] 11.1 Pass 1: email notifications
- [ ] 11.2 Pass 2: SMS (Africa's Talking), templates, preferences, retries
- [ ] 11.3 Pass 3: outbox for reliable delivery
- [ ] 11.4 Frontend: preferences and in-app list

## Phase 12: Frontend Polish and Accessibility

- [ ] 12.1 Design consistency and responsive layout
- [ ] 12.2 Accessibility and keyboard navigation
- [ ] 12.3 Frontend tests (Vitest, React Testing Library)
- [ ] 12.4 End-to-end tests (Playwright)

## Phase 13: Service Extraction

- [ ] 13.1 Written analysis of candidate services
- [ ] 13.2 Extract the first service behind its existing interface
- [ ] 13.3 Gateway, service auth, database per service
- [ ] 13.4 Kafka and the outbox pattern
- [ ] 13.5 Saga for loan disbursement

## Phase 14: Observability

- [ ] 14.1 Structured logging with correlation IDs
- [ ] 14.2 Prometheus and Grafana
- [ ] 14.3 OpenTelemetry tracing and alerts

## Phase 15: Deployment

- [ ] 15.1 Multi-stage Docker builds
- [ ] 15.2 CI/CD, managed database, HTTPS, versioned image tags
- [ ] 15.3 Staging and rollback

## Phase 16: Production Hardening

- [ ] 16.1 Security review and dependency audit
- [ ] 16.2 Backup and restore drills
- [ ] 16.3 Data Protection Act review
- [ ] 16.4 Performance, indexing, load testing

## Phase 17: Optional Advanced Work

- [ ] 17.1 Only if time and a justified need: Kubernetes, IaC, multi-SACCO, USSD

---

## Open notes

- When `.env` is missing, Spring does **not** report a missing property. It sends the literal text `${POSTGRES_PASSWORD}` as the password, so the failure shows up as a database authentication error. Startup validation (task 2.4) should turn this into a clear message.
- Port 5433 is used on the host because Windows blocked 5432 on this machine.
- A backend started from the repo root and one started from `backend/` both find `.env` (two import paths in `application-dev.properties`).