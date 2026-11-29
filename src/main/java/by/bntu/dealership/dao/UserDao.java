package by.bntu.dealership.dao;

import by.bntu.dealership.model.User;

import java.util.List;
import java.util.Optional;

public interface UserDao {
    Optional<User> findByUsername(String username);

    List<User> findAll();

    User create(User user);

    User update(User user);

    void delete(long id);
}

