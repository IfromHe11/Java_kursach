package by.bntu.dealership.dao.jdbc;

import by.bntu.dealership.dao.UserDao;
import by.bntu.dealership.db.ConnectionFactory;
import by.bntu.dealership.exception.DataAccessException;
import by.bntu.dealership.exception.EntityNotFoundException;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class JdbcUserDao implements UserDao {
    private final ConnectionFactory connectionFactory;

    public JdbcUserDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = "SELECT id, username, password_hash, password_salt, role, active FROM users WHERE username = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, username);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось получить пользователя", e);
        }
    }

    @Override
    public List<User> findAll() {
        String sql = "SELECT id, username, password_hash, password_salt, role, active FROM users ORDER BY username";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            List<User> users = new ArrayList<>();
            while (resultSet.next()) {
                users.add(map(resultSet));
            }
            return users;
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось получить пользователей", e);
        }
    }

    @Override
    public User create(User user) {
        String sql = "INSERT INTO users(username, password_hash, password_salt, role, active) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bind(statement, user);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return new User(keys.getLong(1), user.username(), user.passwordHash(), user.passwordSalt(), user.role(), user.active());
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось создать пользователя", e);
        }
    }

    @Override
    public User update(User user) {
        String sql = "UPDATE users SET username = ?, password_hash = ?, password_salt = ?, role = ?, active = ? WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bind(statement, user);
            statement.setLong(6, user.id());
            if (statement.executeUpdate() == 0) {
                throw new EntityNotFoundException("Пользователь не найден: " + user.id());
            }
            return user;
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось изменить пользователя", e);
        }
    }

    @Override
    public void delete(long id) {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM users WHERE id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new EntityNotFoundException("Пользователь не найден: " + id);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось удалить пользователя", e);
        }
    }

    private void bind(PreparedStatement statement, User user) throws SQLException {
        statement.setString(1, user.username());
        statement.setString(2, user.passwordHash());
        statement.setString(3, user.passwordSalt());
        statement.setString(4, user.role().name());
        statement.setBoolean(5, user.active());
    }

    private User map(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getLong("id"),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("password_salt"),
                Role.valueOf(resultSet.getString("role")),
                resultSet.getBoolean("active")
        );
    }
}

