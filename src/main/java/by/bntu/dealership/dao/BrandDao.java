package by.bntu.dealership.dao;

import by.bntu.dealership.model.Brand;

import java.util.List;
import java.util.Optional;

public interface BrandDao {
    List<Brand> findAll();

    Optional<Brand> findById(long id);

    Brand create(String name);

    Brand update(long id, String name);

    void delete(long id);
}

