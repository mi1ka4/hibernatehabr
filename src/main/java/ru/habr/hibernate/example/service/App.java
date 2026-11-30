package ru.habr.hibernate.example.service;


import org.hibernate.SessionFactory;
import org.hibernate.cfg.Configuration;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.habr.hibernate.example.mapper.PublicationMapper;
import ru.habr.hibernate.example.parser.HabrParser;
import ru.habr.hibernate.example.parser.LibraryHabrParser;
import ru.habr.hibernate.example.parser.MockHabrParser;
import ru.habr.hibernate.example.repository.AuthorRepository;
import ru.habr.hibernate.example.repository.CategoryRepository;
import ru.habr.hibernate.example.repository.PublicationRepository;
import ru.habr.hibernate.example.service.utils.H2ConsoleServer;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Настраивает Hibernate и запускает периодическую синхронизацию с Хабром. */
public class App {
    private static final Logger log = LoggerFactory.getLogger(App.class);
    private SessionFactory sessionFactory;
    private ScheduledExecutorService scheduler;
    private H2ConsoleServer h2Console;

    /**
     * Планирует первый цикл синхронизации без начальной задержки. Следующие циклы начинаются
     * через десять минут после завершения предыдущих.
     * configure("hibernate-postgres.cfg.xml") - postgres
     * configure() - временная бд
     */
    public void run() {
        // h2Console = new H2ConsoleServer();
        // h2Console.start();
        try {
            sessionFactory = new Configuration().configure("hibernate-postgres.cfg.xml").buildSessionFactory();
        } catch (Exception e) {
            // TODO: ловить ошибку соединения
        }
        

        AuthorRepository authorRepository = new AuthorRepository(sessionFactory);
        CategoryRepository categoryRepository = new CategoryRepository(sessionFactory);
        PublicationRepository publicationRepository = new PublicationRepository(sessionFactory);
        PublicationMapper mapper = new PublicationMapper();
        HabrSyncService syncService = new HabrSyncService(sessionFactory, authorRepository, categoryRepository, publicationRepository, mapper);

        // HabrParser parser = new MockHabrParser();
        HabrParser parser = new LibraryHabrParser(1,1,1);

        scheduler = Executors.newSingleThreadScheduledExecutor();
        HabrSyncTask syncTask = new HabrSyncTask(parser, syncService);
        scheduler.scheduleWithFixedDelay(syncTask, 0, 10, TimeUnit.MINUTES);

        registerShutdownHook();
    }

    private void registerShutdownHook() {
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            log.info("Остановка приложения, закрытие соединений...");
            
            if (scheduler != null) {
                scheduler.shutdown();
                try {
                    if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                        scheduler.shutdownNow();
                    }
                } catch (InterruptedException e) {
                    scheduler.shutdownNow();
                    Thread.currentThread().interrupt();
                }
            }
            
            if (sessionFactory != null && !sessionFactory.isClosed()) {
                sessionFactory.close();
            }
            
            if (h2Console != null) {
                h2Console.stop();
            }
            
            log.info("Ресурсы успешно освобождены.");
        }));
    }
}