package ru.habr.hibernate.example.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.habr.hibernate.example.dto.ParsedPublicationDto;
import ru.habr.hibernate.example.parser.HabrParser;

import java.time.LocalDateTime;
import java.util.List;

/** Задача синхронизации публикаций, которую запускает планировщик приложения. */
public class HabrSyncTask implements Runnable {
    private static final Logger log = LoggerFactory.getLogger(HabrSyncTask.class);
    
    private final HabrParser parser;
    private final HabrSyncService syncService;

    public HabrSyncTask(HabrParser parser, HabrSyncService syncService) {
        this.parser = parser;
        this.syncService = syncService;
    }

    /**
     * Запрашивает публикации у парсера и передаёт непустой результат сервису синхронизации.
     * Ошибки цикла записывает в журнал.
     */
    @Override
    public void run() {
        try {
            log.info("Запуск синхронизации...");
            List<ParsedPublicationDto> parsedArticles = parser.parseArticles();

            if (!parsedArticles.isEmpty()) {
                syncService.saveOrUpdateArticles(parsedArticles);
                log.info("[{}] Синхронизировано статей: {}", LocalDateTime.now(), parsedArticles.size());
            } else {
                log.info("[{}] Новых данных не получено.", LocalDateTime.now());
            }
        } catch (Exception e) {
            log.error("Ошибка во время выполнения задачи по расписанию: {}", e.getMessage(), e);
        }
    }
}