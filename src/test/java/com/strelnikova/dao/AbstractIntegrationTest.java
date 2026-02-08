package com.strelnikova.dao;

import com.strelnikova.util.HibernateTestUtil;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestInstance;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;

@Testcontainers
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public abstract class AbstractIntegrationTest {

    @Container
    private static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>(
            DockerImageName.parse("postgres:17"))
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    @BeforeAll
    void setUpContainer() {
        postgres.start();
        HibernateTestUtil.initialize(
                postgres.getJdbcUrl(),
                postgres.getUsername(),
                postgres.getPassword()
        );
    }

    @BeforeEach
    void cleanDatabase() {
        try (var session = HibernateTestUtil.getSessionFactory().openSession()) {
            var transaction = session.beginTransaction();
            session.createNativeQuery("TRUNCATE TABLE users", Void.class).executeUpdate();
            transaction.commit();
        }
    }

    @AfterAll
    void tearDown() {
        HibernateTestUtil.shutdown();
        postgres.stop();
    }
}