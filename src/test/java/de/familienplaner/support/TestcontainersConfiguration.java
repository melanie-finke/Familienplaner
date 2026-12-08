package de.familienplaner.support;

import java.nio.charset.StandardCharsets;

import org.springframework.boot.test.autoconfigure.web.servlet.MockMvcBuilderCustomizer;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.utility.DockerImageName;

/**
 * Starts a real PostgreSQL in Docker for the tests (decision 0002), so that tests and operation behave the same.
 */
@TestConfiguration(proxyBeanMethods = false)
public class TestcontainersConfiguration {

    @Bean
    @ServiceConnection
    PostgreSQLContainer<?> postgres() {
        return new PostgreSQLContainer<>(DockerImageName.parse("postgres:17-alpine"));
    }

    /** Read responses as UTF-8 (umlauts, emoji), like a browser does. */
    @Bean
    MockMvcBuilderCustomizer utf8Responses() {
        return builder -> builder.defaultResponseCharacterEncoding(StandardCharsets.UTF_8);
    }

    @Bean
    @Primary
    MutableClock testClock() {
        return new MutableClock();
    }
}
