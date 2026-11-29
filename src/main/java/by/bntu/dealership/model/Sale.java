package by.bntu.dealership.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record Sale(
        Long id,
        long carId,
        long managerId,
        String customerName,
        BigDecimal salePrice,
        LocalDateTime soldAt,
        boolean cancelled
) {
}

