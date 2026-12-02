package by.bntu.dealership.stub;

import by.bntu.dealership.dao.UserDao;
import by.bntu.dealership.exception.EntityNotFoundException;
import by.bntu.dealership.model.User;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryUserDao implements UserDao {
    private final Map<Long, User> values = new LinkedHashMap<>();
    private long sequence = 1;

    @Override
    public Optional<User> findByUsername(String username) {
        return values.values().stream().filter(user -> user.username().equals(username)).findFirst();
    }

    @Override
    public List<User> findAll() {
        return new ArrayList<>(values.values());
    }

    @Override
    public User create(User user) {
        User saved = new User(sequence++, user.username(), user.passwordHash(), user.passwordSalt(), user.role(), user.active());
        values.put(saved.id(), saved);
        return saved;
    }

    @Override
    public User update(User user) {
        if (!values.containsKey(user.id())) throw new EntityNotFoundException("Пользователь не найден");
        values.put(user.id(), user);
        return user;
    }

    @Override
    public void delete(long id) {
        if (values.remove(id) == null) throw new EntityNotFoundException("Пользователь не найден");
    }
}

