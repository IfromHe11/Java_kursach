package by.bntu.dealership.dto;

import by.bntu.dealership.model.CarStatus;

import java.math.BigDecimal;

public record CarSearchCriteria(
        String text,
        CarStatus status,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        String sortBy,
        boolean ascending,
        int limit,
        int offset
) {
    public CarSearchCriteria {
        sortBy = sortBy == null || sortBy.isBlank() ? "brand" : sortBy;
        limit = limit <= 0 ? 50 : Math.min(limit, 200);
        offset = Math.max(offset, 0);
    }
}

