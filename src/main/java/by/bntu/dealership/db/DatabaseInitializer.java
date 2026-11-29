package by.bntu.dealership.db;

import by.bntu.dealership.exception.DataAccessException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class DatabaseInitializer {
    private final ConnectionFactory connectionFactory;

    public DatabaseInitializer(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    public void initialize() {
        try (Connection connection = connectionFactory.getConnection()) {
            executeScript(connection, "/db/schema.sql");
            if (isEmpty(connection, "brands")) {
                executeScript(connection, "/db/data.sql");
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось инициализировать базу данных", e);
        }
    }

    private boolean isEmpty(Connection connection, String table) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery("SELECT COUNT(*) FROM " + table)) {
            resultSet.next();
            return resultSet.getLong(1) == 0;
        }
    }

    private void executeScript(Connection connection, String resource) {
        String script = readResource(resource);
        for (String sql : script.split(";")) {
            String statementText = sql.strip();
            if (!statementText.isEmpty()) {
                try (Statement statement = connection.createStatement()) {
                    statement.execute(statementText);
                } catch (SQLException e) {
                    throw new DataAccessException("Ошибка выполнения " + resource, e);
                }
            }
        }
    }

    private String readResource(String resource) {
        try (InputStream input = DatabaseInitializer.class.getResourceAsStream(resource)) {
            if (input == null) {
                throw new DataAccessException("Ресурс не найден: " + resource, null);
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DataAccessException("Не удалось прочитать ресурс " + resource, e);
        }
    }
}

