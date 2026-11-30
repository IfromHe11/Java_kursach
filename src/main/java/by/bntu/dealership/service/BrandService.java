package by.bntu.dealership.service;

import by.bntu.dealership.dto.Session;
import by.bntu.dealership.model.Brand;

import java.util.List;

public interface BrandService {
    List<Brand> findAll();

    Brand create(Session session, String name);

    Brand update(Session session, long id, String name);

    void delete(Session session, long id);
}

