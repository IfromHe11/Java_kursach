package by.bntu.dealership.service;

import by.bntu.dealership.dto.Session;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.model.User;

import java.util.List;

public interface UserService {
    List<User> findAll(Session session);

    User create(Session session, String username, char[] password, Role role);

    User setActive(Session session, User user, boolean active);

    void delete(Session session, long id);
}

