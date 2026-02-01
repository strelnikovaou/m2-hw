package com.strelnikova;

import com.strelnikova.service.ConsoleService;
import com.strelnikova.util.HibernateUtil;
import lombok.extern.slf4j.Slf4j;


@Slf4j
public class Main {

    public static void main(String[] args) {

        log.info("Launching the User Service application");

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Shutdown hook triggered");
            HibernateUtil.shutdown();
        }));

        try {
            ConsoleService consoleService = new ConsoleService();
            consoleService.start();
        } catch (Exception e) {
            log.error("Critical error in the application: {}", e.getMessage(), e);
        } finally {
            HibernateUtil.shutdown();
            log.info("The application is complete");
        }
    }
}