package com.copelandos.support;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.testcontainers.containers.PostgreSQLContainer;

/**
 * Shared PostgreSQL Testcontainers configuration for integration tests.
 */
public final class PostgresTestSupport {

    private PostgresTestSupport() {
    }

    public static PostgreSQLContainer<?> createContainer(String databaseName) {
        return new PostgreSQLContainer<>("postgres:16-alpine")
                .withDatabaseName(databaseName)
                .withUsername("copelandos")
                .withPassword("copelandos");
    }

    public static void registerDatasource(PostgreSQLContainer<?> postgres, DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }
}
