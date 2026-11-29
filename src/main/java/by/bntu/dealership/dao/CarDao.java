package by.bntu.dealership.dao;

import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.dto.CarSearchCriteria;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.CarStatus;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface CarDao {
    List<Car> search(CarSearchCriteria criteria);

    Optional<Car> findById(long id);

    Optional<Car> findByIdForUpdate(Connection connection, long id) throws SQLException;

    Car create(CarForm form);

    Car update(long id, CarForm form);

    void updateStatus(Connection connection, long id, CarStatus status) throws SQLException;

    void delete(long id);
}

