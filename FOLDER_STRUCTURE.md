sacco-platform/
│
├── .github/
│   └── workflows/
│       └── ci.yml
│
├── .idea/                         
│
├── backend/                       
│   │
│   ├── .idea/                     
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
│   │   │   │           │   └── error/
│   │   │   │           │       └── GlobalExceptionHandler
│   │   │   │           │
│   │   │   │           └── SaccoBackendApplication
│   │   │   │
│   │   │   └── resources/
│   │   │       │
│   │   │       ├── db.migration/
│   │   │       │   └── V1__baseline.sql
│   │   │       │
│   │   │       ├── static/
│   │   │       │
│   │   │       ├── templates/
│   │   │       │
│   │   │       ├── application.properties
│   │   │       │
│   │   │       └── application-dev.properties
│   │   │
│   │   └── test/
│   │       │
│   │       └── java/
│   │           └── com/
│   │               └── sacco/
│   │                   │
│   │                   ├── shared/
│   │                   │   └── error/
│   │                   │       └── GlobalExceptionHandlerTest
│   │                   │
│   │                   ├── support/
│   │                   │   ├── IntegrationTestSupport
│   │                   │   └── TestcontainersConfiguration
│   │                   │
│   │                   └── FlywayMigrationTest
│   │
│   ├── target/                    
│   │
│   ├── .gitattributes
│   ├── .gitignore
│   ├── HELP.md
│   ├── mvnw
│   ├── mvnw.cmd
│   └── pom.xml
│
├── .env
├── .env.example
├── .gitignore
├── CURRENT_STATUS.md
├── docker-compose.yml
├── FOLDER_STRUCTURE.md
└── PROJECT_CHARTER.md