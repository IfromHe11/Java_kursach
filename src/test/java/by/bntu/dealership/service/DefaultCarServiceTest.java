package by.bntu.dealership.service;

import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.dto.CarSearchCriteria;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.AccessDeniedException;
import by.bntu.dealership.exception.BusinessRuleException;
import by.bntu.dealership.exception.ValidationException;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.CarStatus;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.security.AuthorizationService;
import by.bntu.dealership.service.impl.DefaultCarService;
import by.bntu.dealership.stub.InMemoryBrandDao;
import by.bntu.dealership.stub.InMemoryCarDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DefaultCarServiceTest {
    private DefaultCarService service;
    private Session manager;

    @BeforeEach
    void setUp() {
        service = new DefaultCarService(new InMemoryCarDao(), new InMemoryBrandDao(), new AuthorizationService());
        manager = new Session(2, "manager", Role.MANAGER);
    }

    @Test
    void createsValidAvailableCar() {
        Car car = service.create(manager, validForm());
        assertEquals(CarStatus.AVAILABLE, car.status());
    }

    @Test
    void rejectsNegativePrice() {
        CarForm form = new CarForm(1, "Camry", "Comfort", new BigDecimal("-1"), CarStatus.AVAILABLE);
        assertThrows(ValidationException.class, () -> service.create(manager, form));
    }

    @Test
    void rejectsUnknownBrand() {
        CarForm form = new CarForm(999, "Camry", "Comfort", new BigDecimal("100"), CarStatus.AVAILABLE);
        assertThrows(ValidationException.class, () -> service.create(manager, form));
    }

    @Test
    void rejectsSoldInitialStatus() {
        CarForm form = new CarForm(1, "Camry", "Comfort", new BigDecimal("100"), CarStatus.SOLD);
        assertThrows(BusinessRuleException.class, () -> service.create(manager, form));
    }

    @Test
    void allowsAvailableToTestDriveTransition() {
        Car car = service.create(manager, validForm());
        Car changed = service.update(manager, car.id(), new CarForm(1, "Camry", "Comfort",
                new BigDecimal("100"), CarStatus.TEST_DRIVE));
        assertEquals(CarStatus.TEST_DRIVE, changed.status());
    }

    @Test
    void rejectsSoldToAvailableTransition() {
        Car car = service.create(manager, validForm());
        service.update(manager, car.id(), new CarForm(1, "Camry", "Comfort", new BigDecimal("100"), CarStatus.SOLD));
        assertThrows(BusinessRuleException.class, () -> service.update(manager, car.id(), validForm()));
    }

    @Test
    void rejectsInvalidPriceRange() {
        CarSearchCriteria criteria = new CarSearchCriteria("", null, new BigDecimal("200"),
                new BigDecimal("100"), "price", true, 20, 0);
        assertThrows(ValidationException.class, () -> service.search(criteria));
    }

    @Test
    void managerCannotDeleteCar() {
        Car car = service.create(manager, validForm());
        assertThrows(AccessDeniedException.class, () -> service.delete(manager, car.id()));
    }

    private CarForm validForm() {
        return new CarForm(1, "Camry", "Comfort", new BigDecimal("100.00"), CarStatus.AVAILABLE);
    }
}

