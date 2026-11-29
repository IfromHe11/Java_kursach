package by.bntu.dealership.config;

import by.bntu.dealership.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class AppConfig {
    private final Properties properties;

    private AppConfig(Properties properties) {
        this.properties = properties;
    }

    public static AppConfig load() {
        Path primary = Path.of("config.properties");
        Path example = Path.of("config.properties.example");
        Path source = Files.exists(primary) ? primary : example;
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(source)) {
            properties.load(input);
            return new AppConfig(properties);
        } catch (IOException e) {
            throw new DataAccessException("Не удалось прочитать файл настроек " + source, e);
        }
    }

    public String databaseUrl() {
        return required("db.url");
    }

    public String databaseUser() {
        return required("db.user");
    }

    public String databasePassword() {
        return properties.getProperty("db.password", "");
    }

    public long expirationCheckSeconds() {
        String value = properties.getProperty("testdrive.expiration.check.seconds", "30");
        try {
            return Math.max(5, Long.parseLong(value));
        } catch (NumberFormatException e) {
            return 30;
        }
    }

    private String required(String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new DataAccessException("В настройках отсутствует параметр " + key, null);
        }
        return value.trim();
    }
}

