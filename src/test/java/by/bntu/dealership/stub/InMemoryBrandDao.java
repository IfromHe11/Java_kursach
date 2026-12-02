package by.bntu.dealership.stub;

import by.bntu.dealership.dao.BrandDao;
import by.bntu.dealership.exception.EntityNotFoundException;
import by.bntu.dealership.model.Brand;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryBrandDao implements BrandDao {
    private final Map<Long, Brand> values = new LinkedHashMap<>();
    private long sequence = 1;

    public InMemoryBrandDao() {
        values.put(sequence, new Brand(sequence, "Toyota"));
        sequence++;
    }

    @Override
    public List<Brand> findAll() {
        return new ArrayList<>(values.values());
    }

    @Override
    public Optional<Brand> findById(long id) {
        return Optional.ofNullable(values.get(id));
    }

    @Override
    public Brand create(String name) {
        Brand brand = new Brand(sequence++, name);
        values.put(brand.id(), brand);
        return brand;
    }

    @Override
    public Brand update(long id, String name) {
        if (!values.containsKey(id)) throw new EntityNotFoundException("Марка не найдена");
        Brand brand = new Brand(id, name);
        values.put(id, brand);
        return brand;
    }

    @Override
    public void delete(long id) {
        values.remove(id);
    }
}

