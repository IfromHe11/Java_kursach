package by.bntu.dealership.service;

import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.dto.CarSearchCriteria;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.model.Car;

import java.util.List;

public interface CarService {
    List<Car> search(CarSearchCriteria criteria);

    Car get(long id);

    Car create(Session session, CarForm form);

    Car update(Session session, long id, CarForm form);

    void delete(Session session, long id);
}

