package ru.habr.hibernate.example.service.utils;

import org.h2.tools.Server;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class H2ConsoleServer {
    private static final Logger log = LoggerFactory.getLogger(H2ConsoleServer.class);
    private Server webServer;

    public void start() {
        try {
            webServer = Server.createWebServer("-web", "-webAllowOthers", "-webPort", "8082").start();
            log.info("H2 консоль доступна по адресу: {}", webServer.getURL());
        } catch (Exception e) {
            log.error("Не удалось запустить H2 консоль", e);
        }
    }

    public void stop() {
        if (webServer != null) {
            webServer.stop();
            log.info("H2 консоль остановлена");
        }
    }
}