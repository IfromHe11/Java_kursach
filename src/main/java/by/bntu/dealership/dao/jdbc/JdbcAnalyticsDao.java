package by.bntu.dealership.dao.jdbc;

import by.bntu.dealership.dao.AnalyticsDao;
import by.bntu.dealership.db.ConnectionFactory;
import by.bntu.dealership.dto.AnalyticsRow;
import by.bntu.dealership.exception.DataAccessException;
import by.bntu.dealership.model.ReportType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public final class JdbcAnalyticsDao implements AnalyticsDao {
    private final ConnectionFactory connectionFactory;

    public JdbcAnalyticsDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public List<AnalyticsRow> build(ReportType reportType) {
        String sql = switch (reportType) {
            case INVENTORY_BY_STATUS -> """
                    SELECT status AS label, COUNT(*) AS item_count, COALESCE(SUM(price), 0) AS amount
                    FROM cars GROUP BY status HAVING COUNT(*) > 0 ORDER BY status
                    """;
            case SALES_BY_BRAND -> """
                    SELECT b.name AS label, COUNT(s.id) AS item_count, COALESCE(SUM(s.sale_price), 0) AS amount
                    FROM brands b JOIN cars c ON c.brand_id = b.id
                    JOIN sales s ON s.car_id = c.id
                    WHERE s.cancelled = FALSE
                    GROUP BY b.id, b.name HAVING COUNT(s.id) > 0 ORDER BY amount DESC
                    """;
            case SALES_BY_MANAGER -> """
                    SELECT u.username AS label, COUNT(s.id) AS item_count, COALESCE(SUM(s.sale_price), 0) AS amount
                    FROM users u JOIN sales s ON s.manager_id = u.id
                    WHERE s.cancelled = FALSE
                    GROUP BY u.id, u.username HAVING COUNT(s.id) > 0 ORDER BY amount DESC
                    """;
        };
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<AnalyticsRow> rows = new ArrayList<>();
            while (resultSet.next()) {
                rows.add(new AnalyticsRow(
                        resultSet.getString("label"),
                        resultSet.getLong("item_count"),
                        resultSet.getBigDecimal("amount")
                ));
            }
            return rows;
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось построить аналитический отчет", e);
        }
    }
}

