package by.bntu.dealership.dto;

import by.bntu.dealership.model.CarStatus;

import java.math.BigDecimal;

public record CarForm(
        long brandId,
        String model,
        String trimLevel,
        BigDecimal price,
        CarStatus status
) {
}

