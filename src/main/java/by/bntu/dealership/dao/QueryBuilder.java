package by.bntu.dealership.dao;

import by.bntu.dealership.exception.ValidationException;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class QueryBuilder {
    private final String baseSql;
    private final List<String> conditions = new ArrayList<>();
    private final List<Object> parameters = new ArrayList<>();
    private String orderBy;
    private Integer limit;
    private Integer offset;

    public QueryBuilder(String baseSql) {
        this.baseSql = baseSql;
    }

    public QueryBuilder where(String condition, Object value) {
        if (value != null && (!(value instanceof String text) || !text.isBlank())) {
            conditions.add(condition);
            parameters.add(value);
        }
        return this;
    }

    public QueryBuilder whereAnyLike(List<String> columns, String value) {
        if (value != null && !value.isBlank()) {
            String joined = columns.stream().map(column -> "LOWER(" + column + ") LIKE ?").reduce((a, b) -> a + " OR " + b).orElseThrow();
            conditions.add("(" + joined + ")");
            String pattern = "%" + value.toLowerCase() + "%";
            columns.forEach(ignored -> parameters.add(pattern));
        }
        return this;
    }

    public QueryBuilder orderBy(String requested, boolean ascending, Map<String, String> allowedColumns) {
        String column = allowedColumns.get(requested);
        if (column == null) {
            throw new ValidationException("Недопустимое поле сортировки: " + requested);
        }
        orderBy = column + (ascending ? " ASC" : " DESC");
        return this;
    }

    public QueryBuilder page(int limit, int offset) {
        this.limit = Math.max(1, Math.min(limit, 200));
        this.offset = Math.max(0, offset);
        return this;
    }

    public BuiltQuery build() {
        StringBuilder sql = new StringBuilder(baseSql);
        if (!conditions.isEmpty()) {
            sql.append(" WHERE ").append(String.join(" AND ", conditions));
        }
        if (orderBy != null) {
            sql.append(" ORDER BY ").append(orderBy);
        }
        List<Object> bound = new ArrayList<>(parameters);
        if (limit != null) {
            sql.append(" LIMIT ? OFFSET ?");
            bound.add(limit);
            bound.add(offset);
        }
        return new BuiltQuery(sql.toString(), List.copyOf(bound));
    }

    public record BuiltQuery(String sql, List<Object> parameters) {
        public void bind(PreparedStatement statement) throws SQLException {
            for (int i = 0; i < parameters.size(); i++) {
                Object value = parameters.get(i);
                if (value instanceof BigDecimal decimal) {
                    statement.setBigDecimal(i + 1, decimal);
                } else if (value instanceof Enum<?> enumValue) {
                    statement.setString(i + 1, enumValue.name());
                } else {
                    statement.setObject(i + 1, value);
                }
            }
        }
    }
}

