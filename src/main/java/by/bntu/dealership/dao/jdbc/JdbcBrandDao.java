package by.bntu.dealership.dao.jdbc;

import by.bntu.dealership.dao.BrandDao;
import by.bntu.dealership.db.ConnectionFactory;
import by.bntu.dealership.exception.DataAccessException;
import by.bntu.dealership.exception.EntityNotFoundException;
import by.bntu.dealership.model.Brand;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcBrandDao implements BrandDao {
    private final ConnectionFactory connectionFactory;

    public JdbcBrandDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public List<Brand> findAll() {
        String sql = "SELECT id, name FROM brands ORDER BY name";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<Brand> brands = new ArrayList<>();
            while (resultSet.next()) {
                brands.add(map(resultSet));
            }
            return brands;
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось получить марки", e);
        }
    }

    @Override
    public Optional<Brand> findById(long id) {
        String sql = "SELECT id, name FROM brands WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось получить марку", e);
        }
    }

    @Override
    public Brand create(String name) {
        String sql = "INSERT INTO brands(name) VALUES (?)";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, name);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new Brand(keys.getLong(1), name);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось создать марку", e);
        }
    }

    @Override
    public Brand update(long id, String name) {
        String sql = "UPDATE brands SET name = ? WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, name);
            statement.setLong(2, id);
            if (statement.executeUpdate() == 0) {
                throw new EntityNotFoundException("Марка не найдена: " + id);
            }
            return new Brand(id, name);
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось изменить марку", e);
        }
    }

    @Override
    public void delete(long id) {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM brands WHERE id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new EntityNotFoundException("Марка не найдена: " + id);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Нельзя удалить используемую марку", e);
        }
    }

    private Brand map(ResultSet resultSet) throws SQLException {
        return new Brand(resultSet.getLong("id"), resultSet.getString("name"));
    }
}

