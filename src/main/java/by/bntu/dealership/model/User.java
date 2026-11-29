package by.bntu.dealership.model;

public record User(
        Long id,
        String username,
        String passwordHash,
        String passwordSalt,
        Role role,
        boolean active
) {
}

