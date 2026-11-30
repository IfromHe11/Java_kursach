package by.bntu.dealership.security;

import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.AccessDeniedException;
import by.bntu.dealership.model.Role;

public final class AuthorizationService {
    public void requireRole(Session session, Role... allowed) {
        if (session == null) {
            throw new AccessDeniedException("Требуется авторизация");
        }
        for (Role role : allowed) {
            if (role == session.role()) {
                return;
            }
        }
        throw new AccessDeniedException("Недостаточно прав для выполнения операции");
    }
}

