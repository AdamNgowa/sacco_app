# SACCO Platform Project Charter

*Engineering charter, mentoring agreement, architectural guide, learning roadmap and continuity document.*

**Purpose:** This document defines not only what we are building, but how and why we build it. Every new chat should start by sharing this charter, the latest `CURRENT_STATUS.md` and the latest `FOLDER_STRUCTURE.md`.

---

## 1. Project Vision

This project is a **production-quality SACCO (Savings and Credit Cooperative) management platform**: members, savings, shares, loans, guarantors, M-Pesa payments, dividends, reporting and notifications, with a member portal and a staff portal.

It is **not** a toy CRUD app and it is **not** intended to be the biggest SACCO system possible. Its purpose is to build a platform that a real SACCO could plausibly run on, while developing the knowledge and habits expected of a professional Java Backend Engineer (with strong React and TypeScript skills).

Success is measured by the ability to confidently explain architectural decisions in a technical interview, especially around money correctness, concurrency, idempotency and failure handling. It is not measured by how fast features are completed.

### Scope and honesty statement

This is a portfolio project built to production-quality engineering standards. Real use with members' money would additionally need an independent security audit, legal review and SASRA regulatory approval. The README must say so.

---

## 2. Decisions Locked

| Decision | Choice |
|---|---|
| Architecture | **Modular monolith first**, services extracted later (Phase 13) |
| Frontend | Built **alongside every phase**, not after the backend |
| M-Pesa | **Mocked first** behind a `PaymentGateway` interface; real Daraja sandbox integrated later |
| Domain rules | Based on real Kenyan SACCO practice (Co-operative Societies Act, SASRA regulations, Cooperative University knowledge); reviewed by a lecturer or SACCO treasurer before Phases 4 and 7 if possible |
| Repository | **Public** on GitHub, clean history from the first commit |
| Backend stack | Java 21, Spring Boot 4.1.x, Spring Security, Spring Data JPA, PostgreSQL 17, Flyway, Maven |
| Frontend stack | React, TypeScript, TailwindCSS |
| Testing | JUnit, Mockito, Testcontainers on PostgreSQL from day one |

---

## 3. The Three-Pass Ladder

The old rule was: *understand the mechanism first, then introduce the tool that automates it.* We keep it, and extend it. Every major feature is built in up to three passes:

- **Pass 1, Mechanism:** the simplest correct version, so we understand the problem and why it is hard.
- **Pass 2, Professional:** what a real team would ship: validation, concurrency control, idempotency, audit trail, tests on real PostgreSQL.
- **Pass 3, Production:** the best tool for the job: messaging, outbox, saga, observability, hardening.

Rules of the ladder:

1. Pass 1 is never the end. A feature is not finished until its planned passes are done or consciously deferred in writing.
2. We may revisit earlier phases when later phases expose gaps. That is expected, not failure.
3. Every pass ends with a short note: what problem the next pass solves, so the jump is justified rather than fashionable.
4. We never skip Pass 1 for a tool we do not yet understand.

---

## 4. Mentoring Agreement

The assistant acts as a **senior software engineer and mentor**, not someone who simply writes code. The objective is engineering judgment.

Whenever possible:

- Explain concepts from first principles; explain **why** before **how**.
- Build intuition before implementation.
- Introduce one major concept at a time and keep lessons small.
- Connect new concepts to features already built.
- Encourage reasoning over memorization.
- Discuss trade-offs rather than presenting one correct answer.
- Preserve the existing architecture unless new requirements justify a change.
- Preserve the project's commenting style.
- Prefer constructor injection.
- Avoid unnecessary abstraction until there is a clear reason.
- Stop and question architectural decisions rather than accepting them automatically.
- Explain why earlier implementations were appropriate instead of calling them mistakes.

### Working relationship

- Treat the project as if it were built by a small professional team.
- Optimize for understanding that would hold up in an interview.
- **Verify documentation against actual source files** rather than trusting earlier status summaries. Status documents drift.
- Never assume the codebase matches a previous chat. Before modifying a class, ask for the current version; never rewrite from memory.

---

## 5. Core Engineering Philosophy

> Understand the mechanism first, then introduce the tool that automates it.

Examples for this project:

- Manual DTO mapping before MapStruct.
- Hand-written SQL migrations understood before relying on any generator.
- A mock payment gateway before real Daraja.
- A scheduled method with a manual lock before ShedLock.
- Direct service calls and in-process events before Kafka.
- Manual state and forms before React Query or React Hook Form.
- A modular monolith before microservices.

For every abstraction: understand the mechanism, implement it manually, introduce tooling later, then compare both approaches.

---

## 6. Feature Workflow

### Step 1: Architecture and theory (no code)

- **Current project recap:** where we are, what exists, how the feature fits.
- **Theory:** why the feature exists, the problem it solves, how it was solved before, production considerations, alternatives, trade-offs.
- **Domain rules:** the SACCO rules involved, written in plain language and confirmed before coding.
- **Design:** ownership of responsibility, layer and module placement, why this design.

### Step 2: Incremental implementation

For each change: name the file, give its location, say whether it is new or existing, provide complete updated methods or classes, and explain the important lines. After each step: compile, run, test, verify, then continue. Backend and frontend slices of one feature are built together.

### Reflection template (end of every completed feature)

1. **Files Changed**
2. **Why They Changed**
3. **Concepts Learned**
4. **Production Considerations**
5. **Interview Notes** (at least one interview-style question)
6. **Suggested Git Commit Message**

---

## 7. Real-World Engineering Perspective

Whenever a concept is introduced, also discuss how startups would implement it, how larger institutions (banks, large SACCOs) would, how the design evolves as systems grow, common production pitfalls, how it changes in a microservices architecture, and which parts of our version are educational versus likely to remain unchanged in production.

---

## 8. Cross-Cutting Standards (apply to every phase)

### Money and accounting

- Money is always `BigDecimal` with an explicit scale and rounding mode, stored as `NUMERIC` in PostgreSQL. Never `float` or `double`.
- Currency is KES; the model should not make a second currency impossible later.
- Balances are **derived from the ledger**, never edited directly.
- Financial records are **immutable**. Mistakes are corrected with reversing entries, never updates or deletes.

### Correctness

- Every money-moving operation is transactional and idempotent (client-supplied idempotency key).
- Concurrent updates are protected by optimistic locking or explicit row locks, and tested.
- Every external callback is stored first (inbox) and processed once.

### Security and privacy

- No secrets in git, ever. `.env.example` is committed, `.env` is ignored, secret scanning runs from Phase 1.
- Role-based authorization enforced in the filter chain and checked again in the service layer.
- Personal data (ID numbers, phone numbers, next of kin) is treated as sensitive: minimal logging, masking, and Kenya Data Protection Act awareness.
- Only generated test data is used. Never real member data.

### Quality

- Repository and integration tests run on PostgreSQL via Testcontainers, never H2.
- Every custom exception has a handler and a test asserting its status code and JSON body.
- Every flow that cascades, deletes or depends on flush order has a test on real PostgreSQL.
- Tests extend one shared integration base class so Spring reuses a single context and container.
- CI runs the whole suite on every push.
- Review tests that assert a failure as expected outcome whenever a handler is added.

### Documentation

- Architecture Decision Records (ADRs) in `docs/adr/` for every significant decision.
- `CURRENT_STATUS.md` and `FOLDER_STRUCTURE.md` are updated at the end of every phase and verified against source.
- OpenAPI documentation for every endpoint.

---

## 9. Phase Roadmap

Each phase lists its goal, its passes, its frontend slice and its deliverables. Pass 3 items stay deferred until the problem they solve is real.

### Phase 0: Domain and Architecture (no code)

**Goal:** understand the SACCO domain well enough to model it correctly.

- Glossary: member, share capital, non-withdrawable deposits, withdrawable savings, guarantor, loan product, arrears, dividend, rebate, financial year.
- Roles: member, teller, loan officer, credit committee, treasurer, accountant, admin, auditor.
- Business rules written down: loan limit formula (for example a multiple of deposits), guarantor locking, repayment allocation order, interest methods, penalty rules, dormancy.
- Money-handling rules and the ledger chart of accounts (draft).
- ADRs: modular monolith, PostgreSQL, Flyway, immutable ledger, `PaymentGateway` port.
- Module map and dependency rules between modules.

**Deliverable:** domain document and ADR folder.

### Phase 1: Foundations

**Goal:** a professional skeleton before any feature.

- Pass 1: repository layout, Spring Boot app, PostgreSQL in Docker Compose, Flyway migrations, `dev`, `test` and `prod` profiles, health endpoint, React + TypeScript + Tailwind skeleton, shared API client.
- Pass 2: Testcontainers base class, global exception handling with structured error responses, OpenAPI, CI pipeline (build, test, lint) from the first week, secret scanning (git hook and CI), formatting and linting.
- Module boundary enforcement (package structure plus an architecture test such as ArchUnit).

**Deliverable:** green CI on an empty but properly structured project.

### Phase 2: Identity and Security

**Goal:** safe authentication and authorization.

- Pass 1: registration, login, BCrypt, JWT, roles, stateless Spring Security, ownership authorization.
- Pass 2: refresh tokens with rotation, account lockout, password reset, email verification, explicit `authenticated()` rules declared before any wildcard `permitAll`, startup validation of `JWT_SECRET`, authentication failure logging (never tokens or passwords), audit log.
- Pass 3: rate limiting, JWT secret rotation procedure, optional MFA for staff.
- Frontend: login, registration, session restore, protected routes, 401 handling that clears the session and redirects.

### Phase 3: Member Management

**Goal:** the member lifecycle.

- Pass 1: member profile, unique member number, KYC details, next of kin.
- Pass 2: application and approval workflow, status lifecycle (pending, active, dormant, suspended, exited), exit rules, document upload, validation of Kenyan ID and phone formats.
- Pass 3: duplicate detection, data masking and consent records for the Data Protection Act.
- Frontend: member application form, staff approval queue, member profile.

### Phase 4: The Ledger

**Goal:** the financial source of truth. Everything else posts here.

- Pass 1: chart of accounts, journal entries and lines, balanced debits and credits enforced in code.
- Pass 2: immutable entries with reversals, database constraints backing the rules, optimistic locking, idempotency keys, posting API used by all other modules, trial balance, account statements.
- Pass 3: period closing, snapshot balances for performance, reconciliation tooling.
- Frontend: chart of accounts view, journal entry viewer, trial balance for accountants.

**Deliverable:** a ledger you can explain line by line in an interview.

### Phase 5: Savings and Shares

**Goal:** member money in and out, tracked correctly.

- Pass 1: savings and share products, manual deposit and withdrawal by a teller, balances derived from the ledger.
- Pass 2: product rules (minimum balance, withdrawal limits, notice periods), transaction reversals, statements by date range, concurrency tests on simultaneous withdrawals.
- Pass 3: standing orders, bulk deposits from employer payroll files.
- Frontend: member dashboard, transaction history, teller console.

### Phase 6: M-Pesa Integration

**Goal:** mobile money, safely.

- Pass 1: `PaymentGateway` interface and a fake implementation that simulates STK Push, success, failure, timeout, and duplicate and delayed callbacks.
- Pass 2: callback inbox table, idempotent processing so a duplicate callback never double-credits, payment state machine (initiated, pending, completed, failed, expired), C2B and B2C flows, reconciliation job against provider statements.
- Pass 3: real Daraja sandbox adapter, callback signature and source validation, retry with backoff, alerting on stuck payments.
- Frontend: deposit via M-Pesa with live payment status, treasurer reconciliation screen.

### Phase 7: Loans

**Goal:** the most complex domain module.

- Pass 1: loan products, application, flat-interest repayment schedule, manual disbursement.
- Pass 2: loan limit based on savings, guarantors who lock part of their savings, multi-step approval workflow (loan officer, credit committee), reducing-balance interest, repayment allocation order (penalty, interest, principal), early repayment, arrears and classification (performing, watch, substandard, doubtful, loss), full ledger posting for every step.
- Pass 3: restructuring, top-ups and refinancing, write-offs, loan recovery from guarantors.
- Frontend: loan application wizard, guarantor consent, approval queues, repayment schedule and statement.

### Phase 8: Scheduled Jobs

**Goal:** time-driven financial processing that is safe to run more than once.

- Pass 1: scheduled interest accrual, penalty calculation and reminders using Spring `@Scheduled`.
- Pass 2: job idempotency (running twice produces one result), run history table, failure handling, ShedLock so jobs do not run twice across instances.
- Pass 3: job monitoring and alerting, replay of a missed day.
- Frontend: staff job-run history screen.

### Phase 9: Dividends and Year-End

**Goal:** annual member returns and clean books.

- Pass 1: interest on deposits and dividend on shares calculated for a member.
- Pass 2: pro-rata calculation over the year, approval by the committee, posting to the ledger, financial year close with locked periods.
- Pass 3: dividend payout through M-Pesa in bulk, tax withholding rules.
- Frontend: dividend preview, approval screen, member dividend statement.

### Phase 10: Reporting

**Goal:** reports staff and regulators actually ask for.

- Pass 1: PDF and CSV member statements.
- Pass 2: trial balance, income statement, balance sheet, portfolio at risk, arrears ageing, member register, SASRA-style returns (awareness and mapping).
- Pass 3: asynchronous report generation, read-optimized reporting queries or views.
- Frontend: report center with filters and downloads.

### Phase 11: Notifications

**Goal:** members and staff are told what happened.

- Pass 1: email notifications for key events.
- Pass 2: SMS through Africa's Talking, templates, user preferences, delivery status tracking, retry on failure.
- Pass 3: in-process events replaced by an outbox so no notification is lost.
- Frontend: notification preferences and in-app notification list.

### Phase 12: Frontend Polish and Accessibility

Because the frontend is built alongside every phase, this phase is a consolidation pass, not the first frontend work.

- Design system consistency, responsive layout, keyboard navigation and accessibility, error and empty states everywhere, disabled submit buttons while requests are in flight, frontend test expansion (Vitest and React Testing Library), end-to-end tests of the main flows (Playwright).

### Phase 13: Service Extraction

**Goal:** split the monolith where real boundaries have proven themselves.

- Pass 1: identify candidate services from module coupling and change history. Extract the first one (for example notifications) behind the existing interface.
- Pass 2: API gateway, service-to-service authentication, database per service, Kafka for events, **outbox pattern** for reliable publishing, idempotent consumers.
- Pass 3: **saga** for loan disbursement (approval, ledger posting, M-Pesa B2C) with compensation, distributed tracing across services, contract testing.
- This phase is driven by a written analysis of what we gain and lose by each extraction.

### Phase 14: Observability

- Pass 1: structured JSON logging with correlation IDs, Spring Boot Actuator health checks.
- Pass 2: Prometheus metrics, Grafana dashboards, business metrics (payments per minute, failed callbacks, arrears total).
- Pass 3: OpenTelemetry tracing, alerting rules, runbooks.

### Phase 15: Deployment

- Pass 1: multi-stage Docker builds, environment profiles, centralized environment variables, frontend API configuration.
- Pass 2: CI/CD to a cloud VM or platform, managed PostgreSQL, HTTPS, reverse proxy, CORS, versioned image tags and a container registry (never a mutable `latest`), migration strategy, health checks and readiness handling.
- Pass 3: staging environment, automated rollback, blue/green or canary where justified.

### Phase 16: Production Hardening

- **Security:** security review against OWASP Top 10, dependency auditing, secrets manager, non-root containers, container resource limits.
- **Data:** backup and restore drills (a backup is not real until restored), uploads backup strategy, retention and deletion policy.
- **Compliance awareness:** Kenya Data Protection Act (consent, purpose limitation, data subject rights), audit trail review.
- **Performance:** indexing, N+1 query review, connection pool tuning, caching only where measured, load testing with realistic data volumes.
- **Reliability:** retryable cleanup and outbox processing, graceful degradation when M-Pesa or SMS is down.

### Phase 17: Optional Advanced Work

Only with time and a justified need: Kubernetes, infrastructure-as-code, advanced search, multi-SACCO tenancy, mobile app, USSD channel.

---

## 10. Parallel Tracks

These run across phases rather than in one place:

- **Portfolio track:** one short write-up per phase (what problem, what decision, what trade-off), the README, architecture diagram, demo video, Postman collection, live demo link.
- **Interview track:** after each phase, three interview questions and your spoken answers.
- **Algorithms track:** the weekly DSA practice from your training plan continues alongside the build.
- **Career track:** CV updated after every major phase; internship applications (including Safaricom) do not wait for the project to finish.

---

## 11. Repository Structure (initial)

```text
sacco-platform/
├── backend/
│   └── src/main/java/.../
│       ├── identity/
│       ├── member/
│       ├── ledger/
│       ├── savings/
│       ├── payments/
│       ├── loans/
│       ├── dividends/
│       ├── reporting/
│       ├── notifications/
│       └── shared/
├── frontend/
├── docs/
│   ├── adr/
│   └── domain/
├── docker-compose.yml
├── .env.example
├── CURRENT_STATUS.md
├── FOLDER_STRUCTURE.md
├── PROJECT_CHARTER.md
└── README.md
```

The exact structure must always be taken from the latest `FOLDER_STRUCTURE.md`, not from this document. Modules communicate only through public interfaces and events, never by reaching into each other's repositories. This is what makes Phase 13 possible.

---

## 12. Repository Hygiene

- Public repository, MIT license (or all rights reserved, decided once and recorded).
- `.gitignore` and `.env.example` in the very first commit.
- Small, meaningful commits with clear messages; no giant dumps.
- README with disclaimer, architecture diagram, run instructions and live link.

---

## 13. Final Principle

The objective is not simply to finish an application. The objective is to build a platform whose architecture, implementation, trade-offs and evolution can be confidently explained in a professional software engineering interview.

Whenever requirements evolve, treat the codebase as a real product: revisit earlier decisions respectfully, explain why previous solutions were appropriate, justify new changes with new requirements, and keep improving both the software and the engineering process.