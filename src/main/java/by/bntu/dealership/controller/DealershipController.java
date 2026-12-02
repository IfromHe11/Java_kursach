package by.bntu.dealership.controller;

import by.bntu.dealership.dto.AnalyticsRow;
import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.dto.CarSearchCriteria;
import by.bntu.dealership.dto.SaleReceipt;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.model.Brand;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.ReportType;
import by.bntu.dealership.model.TestDrive;
import by.bntu.dealership.service.AnalyticsService;
import by.bntu.dealership.service.AuthService;
import by.bntu.dealership.service.BrandService;
import by.bntu.dealership.service.CarService;
import by.bntu.dealership.service.DealershipOperationsService;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

public final class DealershipController {
    private final AuthService authService;
    private final BrandService brandService;
    private final CarService carService;
    private final DealershipOperationsService operationsService;
    private final AnalyticsService analyticsService;

    public DealershipController(AuthService authService, BrandService brandService, CarService carService,
                                DealershipOperationsService operationsService, AnalyticsService analyticsService) {
        this.authService = authService;
        this.brandService = brandService;
        this.carService = carService;
        this.operationsService = operationsService;
        this.analyticsService = analyticsService;
    }

    public Session login(String username, char[] password) {
        return authService.login(username, password);
    }

    public List<Brand> brands() {
        return brandService.findAll();
    }

    public List<Car> search(CarSearchCriteria criteria) {
        return carService.search(criteria);
    }

    public Car createCar(Session session, CarForm form) {
        return carService.create(session, form);
    }

    public Car updateCar(Session session, long id, CarForm form) {
        return carService.update(session, id, form);
    }

    public void deleteCar(Session session, long id) {
        carService.delete(session, id);
    }

    public SaleReceipt sell(Session session, long carId, String customer, BigDecimal price) {
        return operationsService.sell(session, carId, customer, price);
    }

    public TestDrive startTestDrive(Session session, long carId, String customer,
                                    LocalDateTime startsAt, LocalDateTime endsAt) {
        return operationsService.startTestDrive(session, carId, customer, startsAt, endsAt);
    }

    public void completeTestDrive(Session session, long carId) {
        operationsService.completeTestDrive(session, carId);
    }

    public List<AnalyticsRow> report(Session session, ReportType type) {
        return analyticsService.build(session, type);
    }

    public void exportReport(Session session, ReportType type, Path destination) {
        analyticsService.exportCsv(session, type, destination);
    }
}

