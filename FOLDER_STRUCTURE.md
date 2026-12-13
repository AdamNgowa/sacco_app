# Folder Structure

**Last updated:** 2026-12-12 (backend only, `frontend/` is added in 1.8)

Folders marked *ignored* are not committed. Classes are listed without the `.java` extension.


sacco-platform/
│
├── .githooks/
│   └── pre-commit
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── .idea/                                  (ignored)
│
├── backend/
│   │
│   ├── .idea/                              (ignored)
│   │
│   ├── .mvn/
│   │
│   ├── src/
│   │   │
│   │   ├── main/
│   │   │   │
│   │   │   ├── java/
│   │   │   │   └── com/
│   │   │   │       └── sacco/
│   │   │   │           │
│   │   │   │           ├── shared/
│   │   │   │           │   │
│   │   │   │           │   ├── config/
│   │   │   │           │   │   └── OpenApiConfig
│   │   │   │           │   │
│   │   │   │           │   └── error/
│   │   │   │           │       └── GlobalExceptionHandler
│   │   │   │           │
│   │   │   │           └── SaccoBackendApplication
│   │   │   │
│   │   │   └── resources/
│   │   │       │
│   │   │       ├── db/
│   │   │       │   └── migration/
│   │   │       │       └── V1__baseline.sql
│   │   │       │
│   │   │       ├── static/
│   │   │       │
│   │   │       ├── templates/
│   │   │       │
│   │   │       ├── application.properties
│   │   │       ├── application-dev.properties
│   │   │       └── application-prod.properties
│   │   │
│   │   └── test/
│   │       │
│   │       ├── java/
│   │       │   └── com/
│   │       │       └── sacco/
│   │       │           │
│   │       │           ├── shared/
│   │       │           │   └── error/
│   │       │           │       └── GlobalExceptionHandlerTest
│   │       │           │
│   │       │           ├── support/
│   │       │           │   ├── IntegrationTestSupport
│   │       │           │   └── TestcontainersConfiguration
│   │       │           │
│   │       │           ├── ActiveProfileTest
│   │       │           ├── FlywayMigrationTest
│   │       │           ├── OpenApiDocsTest
│   │       │           └── ProdProfileConfigTest
│   │       │
│   │       └── resources/
│   │           └── application-test.properties
│   │
│   ├── target/                             (ignored)
│   │
│   ├── .gitignore
│   ├── HELP.md
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── .env                                    (ignored, never committed)
├── .env.example
├── .gitattributes
├── .gitignore
├── CURRENT_STATUS.md
├── docker-compose.yml
├── FOLDER_STRUCTURE.md
├── PROJECT_CHARTER.md
└── README.md
