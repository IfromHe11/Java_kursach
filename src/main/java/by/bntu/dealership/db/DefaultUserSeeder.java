package by.bntu.dealership.db;

import by.bntu.dealership.dao.UserDao;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.model.User;
import by.bntu.dealership.security.PasswordHasher;

public final class DefaultUserSeeder {
    private final UserDao userDao;
    private final PasswordHasher passwordHasher;

    public DefaultUserSeeder(UserDao userDao, PasswordHasher passwordHasher) {
        this.userDao = userDao;
        this.passwordHasher = passwordHasher;
    }

    public void seed() {
        createIfMissing("admin", "Admin123!", Role.ADMIN);
        createIfMissing("manager", "Manager123!", Role.MANAGER);
    }

    private void createIfMissing(String username, String password, Role role) {
        if (userDao.findByUsername(username).isEmpty()) {
            PasswordHasher.PasswordData data = passwordHasher.hash(password.toCharArray());
            userDao.create(new User(null, username, data.hash(), data.salt(), role, true));
        }
    }
}

