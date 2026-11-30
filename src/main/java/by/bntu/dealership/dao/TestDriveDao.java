package by.bntu.dealership.dao;

import by.bntu.dealership.model.TestDrive;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface TestDriveDao {
    TestDrive create(Connection connection, long carId, long managerId, String customerName,
                     LocalDateTime startsAt, LocalDateTime endsAt) throws SQLException;

    boolean hasOverlap(Connection connection, long carId, LocalDateTime startsAt, LocalDateTime endsAt) throws SQLException;

    Optional<TestDrive> findActiveByCarForUpdate(Connection connection, long carId) throws SQLException;

    List<TestDrive> findExpired(Connection connection, LocalDateTime now) throws SQLException;

    void complete(Connection connection, long id) throws SQLException;
}

