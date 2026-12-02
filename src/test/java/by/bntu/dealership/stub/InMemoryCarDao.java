package by.bntu.dealership.stub;

import by.bntu.dealership.dao.CarDao;
import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.dto.CarSearchCriteria;
import by.bntu.dealership.exception.EntityNotFoundException;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.CarStatus;

import java.sql.Connection;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public final class InMemoryCarDao implements CarDao {
    private final Map<Long, Car> values = new LinkedHashMap<>();
    private long sequence = 1;

    @Override
    public List<Car> search(CarSearchCriteria criteria) {
        return new ArrayList<>(values.values()).stream()
                .filter(car -> criteria.status() == null || car.status() == criteria.status())
                .filter(car -> criteria.minPrice() == null || car.price().compareTo(criteria.minPrice()) >= 0)
                .filter(car -> criteria.maxPrice() == null || car.price().compareTo(criteria.maxPrice()) <= 0)
                .toList();
    }

    @Override
    public Optional<Car> findById(long id) {
        return Optional.ofNullable(values.get(id));
    }

    @Override
    public Optional<Car> findByIdForUpdate(Connection connection, long id) {
        return findById(id);
    }

    @Override
    public Car create(CarForm form) {
        LocalDateTime now = LocalDateTime.now();
        Car car = new Car(sequence++, form.brandId(), "Toyota", form.model(), form.trimLevel(),
                form.price(), form.status(), now, now);
        values.put(car.id(), car);
        return car;
    }

    @Override
    public Car update(long id, CarForm form) {
        Car old = values.get(id);
        if (old == null) throw new EntityNotFoundException("Автомобиль не найден");
        Car car = new Car(id, form.brandId(), old.brandName(), form.model(), form.trimLevel(),
                form.price(), form.status(), old.createdAt(), LocalDateTime.now());
        values.put(id, car);
        return car;
    }

    @Override
    public void updateStatus(Connection connection, long id, CarStatus status) {
        Car old = values.get(id);
        values.put(id, new Car(old.id(), old.brandId(), old.brandName(), old.model(), old.trimLevel(),
                old.price(), status, old.createdAt(), LocalDateTime.now()));
    }

    @Override
    public void delete(long id) {
        if (values.remove(id) == null) throw new EntityNotFoundException("Автомобиль не найден");
    }
}

