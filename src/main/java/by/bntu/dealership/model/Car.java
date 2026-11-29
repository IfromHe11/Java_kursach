package by.bntu.dealership.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Car(
        Long id,
        long brandId,
        String brandName,
        String model,
        String trimLevel,
        BigDecimal price,
        CarStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}

