package com.sacco.support;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.testcontainers.postgresql.PostgreSQLContainer;

// Extra setup that exists only for tests. It gives the integration tests
// their own throwaway PostgreSQL, so they never depend on whatever database
// happens to be running on this laptop.
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    // Same major version as docker-compose.yml, so tests behave like our real database.
    // Spring Boot reads this container's address and credentials and uses them
    // instead of the datasource settings in application-dev.properties.
    @Bean
    @ServiceConnection
    PostgreSQLContainer postgresContainer() {
        return new PostgreSQLContainer("postgres:17");
    }
}