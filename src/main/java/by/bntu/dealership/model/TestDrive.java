package by.bntu.dealership.model;

import java.time.LocalDateTime;

public record TestDrive(
        Long id,
        long carId,
        long managerId,
        String customerName,
        LocalDateTime startsAt,
        LocalDateTime endsAt,
        boolean completed
) {
}

