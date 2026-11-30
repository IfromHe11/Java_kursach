package by.bntu.dealership.concurrent;

import by.bntu.dealership.service.DealershipOperationsService;

import java.time.Duration;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class BackgroundScheduler implements AutoCloseable {
    private static final Logger LOGGER = Logger.getLogger(BackgroundScheduler.class.getName());
    private final DealershipOperationsService operationsService;
    private final ScheduledExecutorService executor;
    private final long intervalSeconds;

    public BackgroundScheduler(DealershipOperationsService operationsService, long intervalSeconds) {
        this.operationsService = operationsService;
        this.intervalSeconds = Math.max(5, intervalSeconds);
        this.executor = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "test-drive-expiration");
            thread.setDaemon(true);
            return thread;
        });
    }

    public void start() {
        executor.scheduleWithFixedDelay(this::completeExpired, intervalSeconds, intervalSeconds, TimeUnit.SECONDS);
        LOGGER.info("Планировщик завершения тест-драйвов запущен");
    }

    private void completeExpired() {
        try {
            int completed = operationsService.completeExpiredTestDrives();
            if (completed > 0) {
                LOGGER.info(() -> "Автоматически завершено тест-драйвов: " + completed);
            }
        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE, "Ошибка фонового завершения тест-драйвов", e);
        }
    }

    @Override
    public void close() {
        executor.shutdown();
        try {
            if (!executor.awaitTermination(Duration.ofSeconds(5).toMillis(), TimeUnit.MILLISECONDS)) {
                executor.shutdownNow();
            }
        } catch (InterruptedException e) {
            executor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        LOGGER.info("Планировщик завершен");
    }
}

