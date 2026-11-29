package by.bntu.dealership.dto;

import java.math.BigDecimal;

public record AnalyticsRow(String label, long count, BigDecimal amount) {
}

