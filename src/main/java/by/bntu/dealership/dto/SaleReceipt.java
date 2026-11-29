package by.bntu.dealership.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SaleReceipt(
        long saleId,
        long carId,
        String carDescription,
        String customerName,
        BigDecimal salePrice,
        LocalDateTime soldAt
) {
}

