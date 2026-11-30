package by.bntu.dealership.dao;

import by.bntu.dealership.model.Sale;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;

public interface SaleDao {
    Sale create(Connection connection, long carId, long managerId, String customerName,
                BigDecimal salePrice, LocalDateTime soldAt) throws SQLException;
}

