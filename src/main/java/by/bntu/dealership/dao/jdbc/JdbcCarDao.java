package by.bntu.dealership.dao.jdbc;

import by.bntu.dealership.dao.CarDao;
import by.bntu.dealership.dao.QueryBuilder;
import by.bntu.dealership.db.ConnectionFactory;
import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.dto.CarSearchCriteria;
import by.bntu.dealership.exception.DataAccessException;
import by.bntu.dealership.exception.EntityNotFoundException;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.CarStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class JdbcCarDao implements CarDao {
    private static final String SELECT = """
            SELECT c.id, c.brand_id, b.name AS brand_name, c.model, c.trim_level,
                   c.price, c.status, c.created_at, c.updated_at
            FROM cars c JOIN brands b ON b.id = c.brand_id
            """;
    private static final Map<String, String> SORT_COLUMNS = Map.of(
            "brand", "b.name",
            "model", "c.model",
            "price", "c.price",
            "status", "c.status",
            "updatedAt", "c.updated_at"
    );
    private final ConnectionFactory connectionFactory;

    public JdbcCarDao(ConnectionFactory connectionFactory) {
        this.connectionFactory = connectionFactory;
    }

    @Override
    public List<Car> search(CarSearchCriteria criteria) {
        QueryBuilder.BuiltQuery query = new QueryBuilder(SELECT)
                .whereAnyLike(List.of("b.name", "c.model", "c.trim_level"), criteria.text())
                .where("c.status = ?", criteria.status())
                .where("c.price >= ?", criteria.minPrice())
                .where("c.price <= ?", criteria.maxPrice())
                .orderBy(criteria.sortBy(), criteria.ascending(), SORT_COLUMNS)
                .page(criteria.limit(), criteria.offset())
                .build();
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(query.sql())) {
            query.bind(statement);
            try (ResultSet resultSet = statement.executeQuery()) {
                List<Car> cars = new ArrayList<>();
                while (resultSet.next()) {
                    cars.add(map(resultSet));
                }
                return cars;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось выполнить поиск автомобилей", e);
        }
    }

    @Override
    public Optional<Car> findById(long id) {
        try (Connection connection = connectionFactory.getConnection()) {
            return find(connection, id, false);
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось получить автомобиль", e);
        }
    }

    @Override
    public Optional<Car> findByIdForUpdate(Connection connection, long id) throws SQLException {
        return find(connection, id, true);
    }

    private Optional<Car> find(Connection connection, long id, boolean forUpdate) throws SQLException {
        String sql = SELECT + " WHERE c.id = ?" + (forUpdate ? " FOR UPDATE" : "");
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, id);
            try (ResultSet resultSet = statement.executeQuery()) {
                return resultSet.next() ? Optional.of(map(resultSet)) : Optional.empty();
            }
        }
    }

    @Override
    public Car create(CarForm form) {
        String sql = "INSERT INTO cars(brand_id, model, trim_level, price, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            bindForm(statement, form);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return find(connection, keys.getLong(1), false).orElseThrow();
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось добавить автомобиль", e);
        }
    }

    @Override
    public Car update(long id, CarForm form) {
        String sql = "UPDATE cars SET brand_id = ?, model = ?, trim_level = ?, price = ?, status = ?, updated_at = ? WHERE id = ?";
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            bindForm(statement, form);
            statement.setObject(6, LocalDateTime.now());
            statement.setLong(7, id);
            if (statement.executeUpdate() == 0) {
                throw new EntityNotFoundException("Автомобиль не найден: " + id);
            }
            return find(connection, id, false).orElseThrow();
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось изменить автомобиль", e);
        }
    }

    @Override
    public void updateStatus(Connection connection, long id, CarStatus status) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("UPDATE cars SET status = ?, updated_at = ? WHERE id = ?")) {
            statement.setString(1, status.name());
            statement.setObject(2, LocalDateTime.now());
            statement.setLong(3, id);
            if (statement.executeUpdate() == 0) {
                throw new EntityNotFoundException("Автомобиль не найден: " + id);
            }
        }
    }

    @Override
    public void delete(long id) {
        try (Connection connection = connectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM cars WHERE id = ?")) {
            statement.setLong(1, id);
            if (statement.executeUpdate() == 0) {
                throw new EntityNotFoundException("Автомобиль не найден: " + id);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Не удалось удалить автомобиль", e);
        }
    }

    private void bindForm(PreparedStatement statement, CarForm form) throws SQLException {
        statement.setLong(1, form.brandId());
        statement.setString(2, form.model());
        statement.setString(3, form.trimLevel());
        statement.setBigDecimal(4, form.price());
        statement.setString(5, form.status().name());
    }

    private Car map(ResultSet resultSet) throws SQLException {
        return new Car(
                resultSet.getLong("id"),
                resultSet.getLong("brand_id"),
                resultSet.getString("brand_name"),
                resultSet.getString("model"),
                resultSet.getString("trim_level"),
                resultSet.getBigDecimal("price"),
                CarStatus.valueOf(resultSet.getString("status")),
                resultSet.getObject("created_at", LocalDateTime.class),
                resultSet.getObject("updated_at", LocalDateTime.class)
        );
    }
}

