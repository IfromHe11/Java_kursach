package by.bntu.dealership.service.impl;

import by.bntu.dealership.dao.CarDao;
import by.bntu.dealership.dao.SaleDao;
import by.bntu.dealership.dao.TestDriveDao;
import by.bntu.dealership.db.ConnectionFactory;
import by.bntu.dealership.dto.SaleReceipt;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.BusinessRuleException;
import by.bntu.dealership.exception.DataAccessException;
import by.bntu.dealership.exception.EntityNotFoundException;
import by.bntu.dealership.exception.ValidationException;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.CarStatus;
import by.bntu.dealership.model.Role;
import by.bntu.dealership.model.Sale;
import by.bntu.dealership.model.TestDrive;
import by.bntu.dealership.security.AuthorizationService;
import by.bntu.dealership.service.DealershipOperationsService;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

public final class TransactionalDealershipOperationsService implements DealershipOperationsService {
    private final ConnectionFactory connectionFactory;
    private final CarDao carDao;
    private final SaleDao saleDao;
    private final TestDriveDao testDriveDao;
    private final AuthorizationService authorizationService;
    private final ReentrantLock operationLock = new ReentrantLock(true);

    public TransactionalDealershipOperationsService(ConnectionFactory connectionFactory, CarDao carDao,
                                                     SaleDao saleDao, TestDriveDao testDriveDao,
                                                     AuthorizationService authorizationService) {
        this.connectionFactory = connectionFactory;
        this.carDao = carDao;
        this.saleDao = saleDao;
        this.testDriveDao = testDriveDao;
        this.authorizationService = authorizationService;
    }

    @Override
    public SaleReceipt sell(Session session, long carId, String customerName, BigDecimal salePrice) {
        authorizationService.requireRole(session, Role.ADMIN, Role.MANAGER);
        validateCustomer(customerName);
        if (salePrice == null || salePrice.signum() <= 0 || salePrice.scale() > 2) {
            throw new ValidationException("Цена продажи должна быть положительной и иметь не более двух знаков после запятой");
        }
        return inLockedTransaction(connection -> {
            Car car = lockedCar(connection, carId);
            if (car.status() != CarStatus.AVAILABLE) {
                throw new BusinessRuleException("Продать можно только автомобиль в наличии");
            }
            LocalDateTime soldAt = LocalDateTime.now();
            Sale sale = saleDao.create(connection, carId, session.userId(), customerName.trim(), salePrice, soldAt);
            carDao.updateStatus(connection, carId, CarStatus.SOLD);
            String description = car.brandName() + " " + car.model() + " " + car.trimLevel();
            return new SaleReceipt(sale.id(), carId, description, sale.customerName(), sale.salePrice(), soldAt);
        });
    }

    @Override
    public TestDrive startTestDrive(Session session, long carId, String customerName,
                                    LocalDateTime startsAt, LocalDateTime endsAt) {
        authorizationService.requireRole(session, Role.ADMIN, Role.MANAGER);
        validateCustomer(customerName);
        if (startsAt == null || endsAt == null || !endsAt.isAfter(startsAt)) {
            throw new ValidationException("Окончание тест-драйва должно быть позже начала");
        }
        if (startsAt.isBefore(LocalDateTime.now().minusMinutes(1))) {
            throw new ValidationException("Нельзя назначить тест-драйв в прошлом");
        }
        return inLockedTransaction(connection -> {
            Car car = lockedCar(connection, carId);
            if (car.status() != CarStatus.AVAILABLE) {
                throw new BusinessRuleException("Тест-драйв доступен только для автомобиля в наличии");
            }
            if (testDriveDao.hasOverlap(connection, carId, startsAt, endsAt)) {
                throw new BusinessRuleException("Интервал тест-драйва пересекается с существующим");
            }
            TestDrive testDrive = testDriveDao.create(connection, carId, session.userId(), customerName.trim(), startsAt, endsAt);
            carDao.updateStatus(connection, carId, CarStatus.TEST_DRIVE);
            return testDrive;
        });
    }

    @Override
    public void completeTestDrive(Session session, long carId) {
        authorizationService.requireRole(session, Role.ADMIN, Role.MANAGER);
        inLockedTransaction(connection -> {
            Car car = lockedCar(connection, carId);
            if (car.status() != CarStatus.TEST_DRIVE) {
                throw new BusinessRuleException("Автомобиль не находится на тест-драйве");
            }
            TestDrive drive = testDriveDao.findActiveByCarForUpdate(connection, carId)
                    .orElseThrow(() -> new EntityNotFoundException("Активный тест-драйв не найден"));
            testDriveDao.complete(connection, drive.id());
            carDao.updateStatus(connection, carId, CarStatus.AVAILABLE);
            return null;
        });
    }

    @Override
    public int completeExpiredTestDrives() {
        return inLockedTransaction(connection -> {
            List<TestDrive> expired = testDriveDao.findExpired(connection, LocalDateTime.now());
            for (TestDrive drive : expired) {
                testDriveDao.complete(connection, drive.id());
                Car car = lockedCar(connection, drive.carId());
                if (car.status() == CarStatus.TEST_DRIVE) {
                    carDao.updateStatus(connection, drive.carId(), CarStatus.AVAILABLE);
                }
            }
            return expired.size();
        });
    }

    private Car lockedCar(Connection connection, long carId) throws SQLException {
        return carDao.findByIdForUpdate(connection, carId)
                .orElseThrow(() -> new EntityNotFoundException("Автомобиль не найден: " + carId));
    }

    private void validateCustomer(String customerName) {
        if (customerName == null || !customerName.trim().matches("[\\p{L} .'-]{2,120}")) {
            throw new ValidationException("Имя клиента должно содержать 2–120 допустимых символов");
        }
    }

    private <T> T inLockedTransaction(TransactionWork<T> work) {
        operationLock.lock();
        try (Connection connection = connectionFactory.getConnection()) {
            boolean previousAutoCommit = connection.getAutoCommit();
            connection.setAutoCommit(false);
            try {
                T result = work.execute(connection);
                connection.commit();
                return result;
            } catch (Exception e) {
                connection.rollback();
                if (e instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw new DataAccessException("Ошибка транзакционной операции", e);
            } finally {
                connection.setAutoCommit(previousAutoCommit);
            }
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка транзакции", e);
        } finally {
            operationLock.unlock();
        }
    }

    @FunctionalInterface
    private interface TransactionWork<T> {
        T execute(Connection connection) throws Exception;
    }
}

