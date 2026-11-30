package by.bntu.dealership.service;

import by.bntu.dealership.dto.Session;

public interface AuthService {
    Session login(String username, char[] password);
}

