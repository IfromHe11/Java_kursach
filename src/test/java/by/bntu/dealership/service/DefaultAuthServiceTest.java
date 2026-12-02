package by.bntu.dealership.service;

import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.AccessDeniedException;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.model.User;
import by.bntu.dealership.security.PasswordHasher;
import by.bntu.dealership.service.impl.DefaultAuthService;
import by.bntu.dealership.stub.InMemoryUserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultAuthServiceTest {
    private DefaultAuthService service;
    private InMemoryUserDao userDao;

    @BeforeEach
    void setUp() {
        userDao = new InMemoryUserDao();
        PasswordHasher hasher = new PasswordHasher();
        PasswordHasher.PasswordData data = hasher.hash("Secret123!".toCharArray());
        userDao.create(new User(null, "manager", data.hash(), data.salt(), Role.MANAGER, true));
        service = new DefaultAuthService(userDao, hasher);
    }

    @Test
    void logsInWithCorrectPassword() {
        Session session = service.login("manager", "Secret123!".toCharArray());
        assertEquals(Role.MANAGER, session.role());
    }

    @Test
    void rejectsWrongPassword() {
        assertThrows(AccessDeniedException.class, () -> service.login("manager", "Wrong123!".toCharArray()));
    }

    @Test
    void rejectsUnknownUser() {
        assertThrows(AccessDeniedException.class, () -> service.login("nobody", "Secret123!".toCharArray()));
    }

    @Test
    void rejectsInactiveUser() {
        User user = userDao.findByUsername("manager").orElseThrow();
        userDao.update(new User(user.id(), user.username(), user.passwordHash(), user.passwordSalt(), user.role(), false));
        assertThrows(AccessDeniedException.class, () -> service.login("manager", "Secret123!".toCharArray()));
    }
}

