package by.bntu.dealership.service;

import by.bntu.dealership.dto.SaleReceipt;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.model.TestDrive;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public interface DealershipOperationsService {
    SaleReceipt sell(Session session, long carId, String customerName, BigDecimal salePrice);

    TestDrive startTestDrive(Session session, long carId, String customerName,
                             LocalDateTime startsAt, LocalDateTime endsAt);

    void completeTestDrive(Session session, long carId);

    int completeExpiredTestDrives();
}

