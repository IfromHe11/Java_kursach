package by.bntu.dealership.db;

import by.bntu.dealership.config.AppConfig;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class JdbcConnectionFactory implements ConnectionFactory {
    private final String url;
    private final String user;
    private final String password;

    public JdbcConnectionFactory(AppConfig config) {
        this.url = config.databaseUrl();
        this.user = config.databaseUser();
        this.password = config.databasePassword();
    }

    @Override
    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }
}

