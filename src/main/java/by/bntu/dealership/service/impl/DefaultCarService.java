package by.bntu.dealership.service.impl;

import by.bntu.dealership.dao.BrandDao;
import by.bntu.dealership.dao.CarDao;
import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.dto.CarSearchCriteria;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.BusinessRuleException;
import by.bntu.dealership.exception.EntityNotFoundException;
import by.bntu.dealership.exception.ValidationException;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.CarStatus;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.security.AuthorizationService;
import by.bntu.dealership.service.CarService;

import java.math.BigDecimal;
import java.util.List;

public final class DefaultCarService implements CarService {
    private static final BigDecimal MAX_PRICE = new BigDecimal("999999999.99");
    private final CarDao carDao;
    private final BrandDao brandDao;
    private final AuthorizationService authorizationService;

    public DefaultCarService(CarDao carDao, BrandDao brandDao, AuthorizationService authorizationService) {
        this.carDao = carDao;
        this.brandDao = brandDao;
        this.authorizationService = authorizationService;
    }

    @Override
    public List<Car> search(CarSearchCriteria criteria) {
        if (criteria == null) {
            throw new ValidationException("Не заданы параметры поиска");
        }
        if (criteria.minPrice() != null && criteria.maxPrice() != null
                && criteria.minPrice().compareTo(criteria.maxPrice()) > 0) {
            throw new ValidationException("Минимальная цена не может быть больше максимальной");
        }
        return carDao.search(criteria);
    }

    @Override
    public Car get(long id) {
        return carDao.findById(id).orElseThrow(() -> new EntityNotFoundException("Автомобиль не найден: " + id));
    }

    @Override
    public Car create(Session session, CarForm form) {
        authorizationService.requireRole(session, Role.ADMIN, Role.MANAGER);
        validate(form);
        if (form.status() != CarStatus.AVAILABLE) {
            throw new BusinessRuleException("Новый автомобиль должен иметь статус AVAILABLE");
        }
        return carDao.create(form);
    }

    @Override
    public Car update(Session session, long id, CarForm form) {
        authorizationService.requireRole(session, Role.ADMIN, Role.MANAGER);
        validate(form);
        Car current = get(id);
        if (current.status() != form.status() && !current.status().canTransitionTo(form.status())) {
            throw new BusinessRuleException("Недопустимый переход статуса: " + current.status() + " -> " + form.status());
        }
        return carDao.update(id, form);
    }

    @Override
    public void delete(Session session, long id) {
        authorizationService.requireRole(session, Role.ADMIN);
        Car car = get(id);
        if (car.status() == CarStatus.SOLD) {
            throw new BusinessRuleException("Проданный автомобиль нельзя удалить");
        }
        carDao.delete(id);
    }

    private void validate(CarForm form) {
        if (form == null) {
            throw new ValidationException("Данные автомобиля не заполнены");
        }
        if (brandDao.findById(form.brandId()).isEmpty()) {
            throw new ValidationException("Выбрана неизвестная марка");
        }
        validateText(form.model(), "Модель", 2, 80);
        validateText(form.trimLevel(), "Комплектация", 1, 120);
        if (form.price() == null || form.price().scale() > 2 || form.price().signum() <= 0
                || form.price().compareTo(MAX_PRICE) > 0) {
            throw new ValidationException("Цена должна быть положительным числом с двумя знаками после запятой");
        }
        if (form.status() == null) {
            throw new ValidationException("Не выбран статус автомобиля");
        }
    }

    private void validateText(String value, String field, int min, int max) {
        if (value == null || value.trim().length() < min || value.trim().length() > max
                || !value.trim().matches("[\\p{L}0-9 .,'()/+-]+")) {
            throw new ValidationException(field + " содержит недопустимое значение");
        }
    }
}

