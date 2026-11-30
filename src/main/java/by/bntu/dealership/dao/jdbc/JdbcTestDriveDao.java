package by.bntu.dealership.dao.jdbc;

import by.bntu.dealership.dao.TestDriveDao;
import by.bntu.dealership.model.TestDrive;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcTestDriveDao implements TestDriveDao {
    @Override
    public TestDrive create(Connection connection, long carId, long managerId, String customerName,
                            LocalDateTime startsAt, LocalDateTime endsAt) throws SQLException {
        String sql = "INSERT INTO test_drives(car_id, manager_id, customer_name, starts_at, ends_at, completed) VALUES (?, ?, ?, ?, ?, FALSE)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, carId);
            statement.setLong(2, managerId);
            statement.setString(3, customerName);
            statement.setObject(4, startsAt);
            statement.setObject(5, endsAt);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new TestDrive(keys.getLong(1), carId, managerId, customerName, startsAt, endsAt, false);
            }
        }
    }

    @Override
    public boolean hasOverlap(Connection connection, long carId, LocalDateTime startsAt, LocalDateTime endsAt) throws SQLException {
        String sql = """
                SELECT COUNT(*) FROM test_drives
                WHERE car_id = ? AND completed = FALSE AND starts_at < ? AND ends_at > ?
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, carId);
            statement.setObject(2, endsAt);
            statement.setObject(3, startsAt);
            try (ResultSet resultSet = statement.executeQuery()) {
                resultSet.next();
                return resultSet.getLong(1) > 0;
            }
        }
    }

    @Override
    public Optional<TestDrive> findActiveByCarForUpdate(Connection connection, long carId) throws SQLException {
        String sql = """
                SELECT id, car_id, manager_id, customer_name, starts_at, ends_at, completed
                FROM test_drives WHERE car_id = ? AND completed = FALSE FOR UPDATE
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, carId);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    @Override
    public List<TestDrive> findExpired(Connection connection, LocalDateTime now) throws SQLException {
        String sql = """
                SELECT id, car_id, manager_id, customer_name, starts_at, ends_at, completed
                FROM test_drives WHERE completed = FALSE AND ends_at <= ? FOR UPDATE
                """;
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, now);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<TestDrive> result = new ArrayList<>();
                while (resultSet.next()) {
                    result.add(map(resultSet));
                }
                return result;
            }
        }
    }

    @Override
    public void complete(Connection connection, long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE test_drives SET completed = TRUE WHERE id = ?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    private TestDrive map(ResultSet resultSet) throws SQLException {
        return new TestDrive(
                resultSet.getLong("id"),
                resultSet.getLong("car_id"),
                resultSet.getLong("manager_id"),
                resultSet.getString("customer_name"),
                resultSet.getObject("starts_at", LocalDateTime.class),
                resultSet.getObject("ends_at", LocalDateTime.class),
                resultSet.getBoolean("completed")
        );
    }
}

