package by.bntu.dealership.dao.jdbc;

import by.bntu.dealership.dao.SaleDao;
import by.bntu.dealership.model.Sale;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;

public final class JdbcSaleDao implements SaleDao {
    @Override
    public Sale create(Connection connection, long carId, long managerId, String customerName,
                       BigDecimal salePrice, LocalDateTime soldAt) throws SQLException {
        String sql = "INSERT INTO sales(car_id, manager_id, customer_name, sale_price, sold_at, cancelled) VALUES (?, ?, ?, ?, ?, FALSE)";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setLong(1, carId);
            statement.setLong(2, managerId);
            statement.setString(3, customerName);
            statement.setBigDecimal(4, salePrice);
            statement.setObject(5, soldAt);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Sale(keys.getLong(1), carId, managerId, customerName, salePrice, soldAt, false);
            }
        }
    }
}

