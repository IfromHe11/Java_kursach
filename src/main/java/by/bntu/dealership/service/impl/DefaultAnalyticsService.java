package by.bntu.dealership.service.impl;

import by.bntu.dealership.dao.AnalyticsDao;
import by.bntu.dealership.dto.AnalyticsRow;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.DataAccessException;
import by.bntu.dealership.exception.ValidationException;
import by.bntu.dealership.model.ReportType;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.security.AuthorizationService;
import by.bntu.dealership.service.AnalyticsService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public final class DefaultAnalyticsService implements AnalyticsService {
    private static final byte[] UTF8_BOM = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
    private final AnalyticsDao analyticsDao;
    private final AuthorizationService authorizationService;

    public DefaultAnalyticsService(AnalyticsDao analyticsDao, AuthorizationService authorizationService) {
        this.analyticsDao = analyticsDao;
        this.authorizationService = authorizationService;
    }

    @Override
    public List<AnalyticsRow> build(Session session, ReportType type) {
        authorizationService.requireRole(session, Role.ADMIN, Role.MANAGER);
        if (type == null) {
            throw new ValidationException("Не выбран тип отчета");
        }
        return analyticsDao.build(type);
    }

    @Override
    public void exportCsv(Session session, ReportType type, Path destination) {
        List<AnalyticsRow> rows = build(session, type);
        if (destination == null) {
            throw new ValidationException("Не выбран файл для экспорта");
        }
        List<String> lines = new ArrayList<>();
        lines.add("Показатель;Количество;Сумма");
        for (AnalyticsRow row : rows) {
            lines.add(escape(row.label()) + ";" + row.count() + ";" + row.amount().toPlainString());
        }
        String csv = String.join("\r\n", lines) + "\r\n";
        try {
            Path parent = destination.toAbsolutePath().getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            Files.write(destination, UTF8_BOM, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
            Files.writeString(destination, csv, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new DataAccessException("Не удалось экспортировать отчет", e);
        }
    }

    private String escape(String value) {
        String safe = value == null ? "" : value.replace("\"", "\"\"");
        return safe.contains(";") || safe.contains("\"") || safe.contains("\n") ? "\"" + safe + "\"" : safe;
    }
}

