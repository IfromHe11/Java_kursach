package by.bntu.dealership.ui;

import by.bntu.dealership.model.Car;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;

public final class CarTableModel extends AbstractTableModel {
    private static final String[] COLUMNS = {"ID", "Марка", "Модель", "Комплектация", "Цена", "Статус"};
    private List<Car> cars = new ArrayList<>();

    public void setCars(List<Car> cars) {
        this.cars = new ArrayList<>(cars);
        fireTableDataChanged();
    }

    public Car get(int row) {
        return cars.get(row);
    }

    @Override
    public int getRowCount() {
        return cars.size();
    }

    @Override
    public int getColumnCount() {
        return COLUMNS.length;
    }

    @Override
    public String getColumnName(int column) {
        return COLUMNS[column];
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Car car = cars.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> car.id();
            case 1 -> car.brandName();
            case 2 -> car.model();
            case 3 -> car.trimLevel();
            case 4 -> car.price();
            case 5 -> car.status();
            default -> "";
        };
    }
}

