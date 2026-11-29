package by.bntu.dealership.dto;

import by.bntu.dealership.model.Role;

public record Session(long userId, String username, Role role) {
    public boolean isAdmin() {
        return role == Role.ADMIN;
    }
}

