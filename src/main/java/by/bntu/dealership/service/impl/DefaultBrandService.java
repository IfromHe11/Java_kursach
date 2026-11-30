package by.bntu.dealership.service.impl;

import by.bntu.dealership.dao.BrandDao;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.ValidationException;
import by.bntu.dealership.model.Brand;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.security.AuthorizationService;
import by.bntu.dealership.service.BrandService;

import java.util.List;

public final class DefaultBrandService implements BrandService {
    private final BrandDao brandDao;
    private final AuthorizationService authorizationService;

    public DefaultBrandService(BrandDao brandDao, AuthorizationService authorizationService) {
        this.brandDao = brandDao;
        this.authorizationService = authorizationService;
    }

    @Override
    public List<Brand> findAll() {
        return brandDao.findAll();
    }

    @Override
    public Brand create(Session session, String name) {
        authorizationService.requireRole(session, Role.ADMIN);
        return brandDao.create(validate(name));
    }

    @Override
    public Brand update(Session session, long id, String name) {
        authorizationService.requireRole(session, Role.ADMIN);
        return brandDao.update(id, validate(name));
    }

    @Override
    public void delete(Session session, long id) {
        authorizationService.requireRole(session, Role.ADMIN);
        brandDao.delete(id);
    }

    private String validate(String name) {
        if (name == null || !name.trim().matches("[\\p{L}0-9 .'-]{2,80}")) {
            throw new ValidationException("Название марки должно содержать 2–80 допустимых символов");
        }
        return name.trim();
    }
}

