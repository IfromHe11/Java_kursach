package by.bntu.dealership.service.impl;

import by.bntu.dealership.dao.UserDao;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.AccessDeniedException;
import by.bntu.dealership.model.User;
import by.bntu.dealership.security.PasswordHasher;
import by.bntu.dealership.service.AuthService;

import java.util.Arrays;

public final class DefaultAuthService implements AuthService {
    private final UserDao userDao;
    private final PasswordHasher passwordHasher;

    public DefaultAuthService(UserDao userDao, PasswordHasher passwordHasher) {
        this.userDao = userDao;
        this.passwordHasher = passwordHasher;
    }

    @Override
    public Session login(String username, char[] password) {
        char[] suppliedPassword = password == null ? new char[0] : password;
        try {
            User user = userDao.findByUsername(username == null ? "" : username.trim())
                    .filter(User::active)
                    .orElseThrow(() -> new AccessDeniedException("Неверный логин или пароль"));
            if (!passwordHasher.matches(suppliedPassword, user.passwordHash(), user.passwordSalt())) {
                throw new AccessDeniedException("Неверный логин или пароль");
            }
            return new Session(user.id(), user.username(), user.role());
        } finally {
            Arrays.fill(suppliedPassword, '\0');
        }
    }
}

