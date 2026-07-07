package com.copelandos;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Verifies that all Flyway migrations produce a schema compatible with the JPA entity model.
 * Uses a clean PostgreSQL database and Hibernate {@code ddl-auto=validate} (from application.yml).
 */
@SpringBootTest
@Testcontainers
@ActiveProfiles("test")
class FlywaySchemaValidationIntegrationTest {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("copelandos_schema_test")
            .withUsername("copelandos")
            .withPassword("copelandos");

    @DynamicPropertySource
    static void configureDatasource(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "validate");
        registry.add("spring.flyway.enabled", () -> "true");
    }

    @Test
    void flywaySchemaMatchesJpaEntitiesUnderValidateMode() {
        // Context startup runs Flyway migrations then Hibernate schema validation.
    }
}
