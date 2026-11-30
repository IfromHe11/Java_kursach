package by.bntu.dealership.service.impl;

import by.bntu.dealership.dao.UserDao;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.ValidationException;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.model.User;
import by.bntu.dealership.security.AuthorizationService;
import by.bntu.dealership.security.PasswordHasher;
import by.bntu.dealership.service.UserService;

import java.util.Arrays;
import java.util.List;

public final class DefaultUserService implements UserService {
    private final UserDao userDao;
    private final PasswordHasher passwordHasher;
    private final AuthorizationService authorizationService;

    public DefaultUserService(UserDao userDao, PasswordHasher passwordHasher, AuthorizationService authorizationService) {
        this.userDao = userDao;
        this.passwordHasher = passwordHasher;
        this.authorizationService = authorizationService;
    }

    @Override
    public List<User> findAll(Session session) {
        authorizationService.requireRole(session, Role.ADMIN);
        return userDao.findAll();
    }

    @Override
    public User create(Session session, String username, char[] password, Role role) {
        authorizationService.requireRole(session, Role.ADMIN);
        validate(username, password, role);
        try {
            PasswordHasher.PasswordData data = passwordHasher.hash(password);
            return userDao.create(new User(null, username.trim(), data.hash(), data.salt(), role, true));
        } finally {
            Arrays.fill(password, '\0');
        }
    }

    @Override
    public User setActive(Session session, User user, boolean active) {
        authorizationService.requireRole(session, Role.ADMIN);
        if (session.userId() == user.id() && !active) {
            throw new ValidationException("Нельзя отключить собственную учетную запись");
        }
        return userDao.update(new User(user.id(), user.username(), user.passwordHash(), user.passwordSalt(), user.role(), active));
    }

    @Override
    public void delete(Session session, long id) {
        authorizationService.requireRole(session, Role.ADMIN);
        if (session.userId() == id) {
            throw new ValidationException("Нельзя удалить собственную учетную запись");
        }
        userDao.delete(id);
    }

    private void validate(String username, char[] password, Role role) {
        if (username == null || !username.matches("[A-Za-z0-9_.-]{3,50}")) {
            throw new ValidationException("Логин должен содержать 3–50 латинских букв, цифр или символов _.-");
        }
        if (password == null || password.length < 8) {
            throw new ValidationException("Пароль должен содержать не менее 8 символов");
        }
        if (role == null) {
            throw new ValidationException("Не выбрана роль");
        }
    }
}

