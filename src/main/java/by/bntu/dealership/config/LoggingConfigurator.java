package by.bntu.dealership.config;

import by.bntu.dealership.exception.DealershipException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.LogManager;

public final class LoggingConfigurator {
    private LoggingConfigurator() {
    }

    public static void configure() {
        try {
            Files.createDirectories(Path.of("logs"));
            try (InputStream input = LoggingConfigurator.class.getResourceAsStream("/logging.properties")) {
                if (input == null) {
                    throw new IOException("logging.properties не найден");
                }
                LogManager.getLogManager().readConfiguration(input);
            }
        } catch (IOException e) {
            throw new DealershipException("Не удалось настроить логирование", e);
        }
    }
}

