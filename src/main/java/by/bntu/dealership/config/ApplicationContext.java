package by.bntu.dealership.config;

import by.bntu.dealership.concurrent.BackgroundScheduler;
import by.bntu.dealership.controller.DealershipController;
import by.bntu.dealership.dao.AnalyticsDao;
import by.bntu.dealership.dao.BrandDao;
import by.bntu.dealership.dao.CarDao;
import by.bntu.dealership.dao.SaleDao;
import by.bntu.dealership.dao.TestDriveDao;
import by.bntu.dealership.dao.UserDao;
import by.bntu.dealership.dao.jdbc.JdbcAnalyticsDao;
import by.bntu.dealership.dao.jdbc.JdbcBrandDao;
import by.bntu.dealership.dao.jdbc.JdbcCarDao;
import by.bntu.dealership.dao.jdbc.JdbcSaleDao;
import by.bntu.dealership.dao.jdbc.JdbcTestDriveDao;
import by.bntu.dealership.dao.jdbc.JdbcUserDao;
import by.bntu.dealership.db.ConnectionFactory;
import by.bntu.dealership.db.DatabaseInitializer;
import by.bntu.dealership.db.DefaultUserSeeder;
import by.bntu.dealership.db.JdbcConnectionFactory;
import by.bntu.dealership.security.AuthorizationService;
import by.bntu.dealership.security.PasswordHasher;
import by.bntu.dealership.service.AnalyticsService;
import by.bntu.dealership.service.AuthService;
import by.bntu.dealership.service.BrandService;
import by.bntu.dealership.service.CarService;
import by.bntu.dealership.service.DealershipOperationsService;
import by.bntu.dealership.service.impl.DefaultAnalyticsService;
import by.bntu.dealership.service.impl.DefaultAuthService;
import by.bntu.dealership.service.impl.DefaultBrandService;
import by.bntu.dealership.service.impl.DefaultCarService;
import by.bntu.dealership.service.impl.TransactionalDealershipOperationsService;

public final class ApplicationContext implements AutoCloseable {
    private final DealershipController controller;
    private final BackgroundScheduler scheduler;

    private ApplicationContext(DealershipController controller, BackgroundScheduler scheduler) {
        this.controller = controller;
        this.scheduler = scheduler;
    }

    public static ApplicationContext create() {
        AppConfig config = AppConfig.load();
        ConnectionFactory connectionFactory = new JdbcConnectionFactory(config);
        new DatabaseInitializer(connectionFactory).initialize();

        BrandDao brandDao = new JdbcBrandDao(connectionFactory);
        CarDao carDao = new JdbcCarDao(connectionFactory);
        UserDao userDao = new JdbcUserDao(connectionFactory);
        SaleDao saleDao = new JdbcSaleDao();
        TestDriveDao testDriveDao = new JdbcTestDriveDao();
        AnalyticsDao analyticsDao = new JdbcAnalyticsDao(connectionFactory);

        PasswordHasher passwordHasher = new PasswordHasher();
        AuthorizationService authorization = new AuthorizationService();
        new DefaultUserSeeder(userDao, passwordHasher).seed();

        AuthService authService = new DefaultAuthService(userDao, passwordHasher);
        BrandService brandService = new DefaultBrandService(brandDao, authorization);
        CarService carService = new DefaultCarService(carDao, brandDao, authorization);
        DealershipOperationsService operations = new TransactionalDealershipOperationsService(
                connectionFactory, carDao, saleDao, testDriveDao, authorization);
        AnalyticsService analyticsService = new DefaultAnalyticsService(analyticsDao, authorization);

        DealershipController controller = new DealershipController(
                authService, brandService, carService, operations, analyticsService);
        BackgroundScheduler scheduler = new BackgroundScheduler(operations, config.expirationCheckSeconds());
        scheduler.start();
        return new ApplicationContext(controller, scheduler);
    }

    public DealershipController controller() {
        return controller;
    }

    @Override
    public void close() {
        scheduler.close();
    }
}

