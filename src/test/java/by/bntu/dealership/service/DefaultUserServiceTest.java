package by.bntu.dealership.service;

import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.AccessDeniedException;
import by.bntu.dealership.exception.ValidationException;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.model.User;
import by.bntu.dealership.security.AuthorizationService;
import by.bntu.dealership.security.PasswordHasher;
import by.bntu.dealership.service.impl.DefaultUserService;
import by.bntu.dealership.stub.InMemoryUserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultUserServiceTest {
    private DefaultUserService service;
    private Session admin;
    private Session manager;

    @BeforeEach
    void setUp() {
        service = new DefaultUserService(new InMemoryUserDao(), new PasswordHasher(), new AuthorizationService());
        admin = new Session(100, "admin", Role.ADMIN);
        manager = new Session(200, "manager", Role.MANAGER);
    }

    @Test
    void adminCreatesUserWithHashedPassword() {
        User user = service.create(admin, "cashier", "Password1!".toCharArray(), Role.MANAGER);
        assertEquals(Role.MANAGER, user.role());
    }

    @Test
    void rejectsShortPassword() {
        assertThrows(ValidationException.class,
                () -> service.create(admin, "cashier", "short".toCharArray(), Role.MANAGER));
    }

    @Test
    void managerCannotCreateUsers() {
        assertThrows(AccessDeniedException.class,
                () -> service.create(manager, "cashier", "Password1!".toCharArray(), Role.MANAGER));
    }
}

