package ru.habr.hibernate.example.scheduler;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

import ru.habr.hibernate.example.TestData;
import ru.habr.hibernate.example.parser.HabrParser;
import ru.habr.hibernate.example.service.HabrSyncService;
import ru.habr.hibernate.example.service.HabrSyncTask;

public class HabrSyncSchedulerTest {

    private final String URL = "https://habr.com/ru/articles/1/";

    private static ScheduledFuture<?> schedule(
        ScheduledExecutorService executor, Runnable task, Duration delay) {
        return executor.scheduleWithFixedDelay(task, 0, delay.toNanos(), TimeUnit.NANOSECONDS);
    }

    @Test
    void runsAgainAfterDelay() throws InterruptedException {
        var executor = Executors.newSingleThreadScheduledExecutor();
        var delay = Duration.ofMillis(40);
        var calls = new AtomicInteger();
        var secondRun = new CountDownLatch(1);
        var times = new long[2];

        try {
            schedule(executor, () -> {
                int call = calls.incrementAndGet();
                if (call == 1) 
                    times[0] = System.nanoTime();
                else if (call == 2) {
                    times[1] = System.nanoTime();
                    secondRun.countDown();
                }
            }, delay);

            assertTrue(secondRun.await(5, TimeUnit.SECONDS), "Второй запуск не произошёл");
            assertTrue(times[1] - times[0] >= delay.toNanos(), "Задача запустилась слишком рано");
        } finally {
            executor.shutdownNow();
        }
    }

    @Test
    void continuesAfterError() throws InterruptedException {
        var executor = Executors.newSingleThreadScheduledExecutor();
        var parser = mock(HabrParser.class);
        var service = mock(HabrSyncService.class);
        var data = List.of(TestData.dto(URL, "Статья", 100, "4.20", "alice", "java"));
        var savedAfterFailure = new CountDownLatch(1);

        when(parser.parseArticles())
                .thenThrow(new IllegalStateException("Сбой парсера"))
                .thenReturn(data);
        doAnswer(call -> {
            savedAfterFailure.countDown();
            return null;
        }).when(service).saveOrUpdateArticles(data);

        try {
            schedule(executor, new HabrSyncTask(parser, service), Duration.ofMillis(40));

            assertTrue(savedAfterFailure.await(5, TimeUnit.SECONDS),
                    "После сбоя данные не дошли до сервиса");
            verify(parser, atLeast(2)).parseArticles();
            verify(service, atLeastOnce()).saveOrUpdateArticles(data);
        } finally {
            executor.shutdownNow();
        }
    }
}
