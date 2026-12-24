package com.cohobby.support;

import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.test.context.ActiveProfiles;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Testcontainers;

/**
 * Base class for integration tests (*IT) against a real PostgreSQL: the whole application with the
 * test profile and MockMvc. Skipped without Docker; CI fails instead (see .github/workflows/ci.yml).
 *
 * <p>One container is started for all subclasses and never stopped, and Spring reuses the
 * application context between them, so the suite starts PostgreSQL once. The database is shared:
 * a test cleans up the rows it creates and never deletes the seeded tags (V2__seed_tags.sql).
 *
 * <pre>
 * class GroupApiIT extends PostgresIntegrationTest {
 *     &#64;Autowired MockMvc mockMvc;
 *     ...
 * }
 * </pre>
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Testcontainers(disabledWithoutDocker = true)
public abstract class PostgresIntegrationTest {

    @ServiceConnection
    protected static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine");

    static {
        // Started here and not with @Container, which would stop it after the first test class.
        if (org.testcontainers.DockerClientFactory.instance().isDockerAvailable()) {
            POSTGRES.start();
        }
    }
}
