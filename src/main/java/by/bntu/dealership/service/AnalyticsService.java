package by.bntu.dealership.service;

import by.bntu.dealership.dto.AnalyticsRow;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.model.ReportType;

import java.nio.file.Path;
import java.util.List;

public interface AnalyticsService {
    List<AnalyticsRow> build(Session session, ReportType type);

    void exportCsv(Session session, ReportType type, Path destination);
}

