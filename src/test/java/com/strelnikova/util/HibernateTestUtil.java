package com.strelnikova.util;

import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;


import java.util.Properties;

@Slf4j
public class HibernateTestUtil {
    private static SessionFactory sessionFactory;

    public static void initialize(String jdbcUrl, String username, String password) {
        try {
            LiquibaseTestUtil.runMigrations(jdbcUrl, username, password);
            final Properties properties = getProperties(jdbcUrl, username, password);

            Configuration configuration = new Configuration();
            configuration.setProperties(properties);
            configuration.addAnnotatedClass(com.strelnikova.model.User.class);

            sessionFactory = configuration.buildSessionFactory();
            log.info("Test SessionFactory initialized with Testcontainers");
        } catch (Exception e) {
            log.error("Failed to initialize test SessionFactory", e);
            throw new RuntimeException(e);
        }
    }

    private static Properties getProperties(String jdbcUrl, String username, String password) {
        Properties properties = new Properties();
        properties.put("hibernate.connection.driver_class", "org.postgresql.Driver");
        properties.put("hibernate.connection.url", jdbcUrl);
        properties.put("hibernate.connection.username", username);
        properties.put("hibernate.connection.password", password);
        return properties;
    }

    public static SessionFactory getSessionFactory() {
        if (sessionFactory == null || sessionFactory.isClosed()) {
            throw new IllegalStateException("SessionFactory not initialized. Call initialize() first.");
        }
        return sessionFactory;
    }

    public static void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
            log.info("Test SessionFactory closed");
        }
    }
}