package by.bntu.dealership.dao;

import by.bntu.dealership.dto.AnalyticsRow;
import by.bntu.dealership.model.ReportType;

import java.util.List;

public interface AnalyticsDao {
    List<AnalyticsRow> build(ReportType reportType);
}

