package by.bntu.dealership.ui;

import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.model.Brand;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.CarStatus;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.util.List;

public final class CarFormDialog {
    private CarFormDialog() {
    }

    public static CarForm show(Component parent, List<Brand> brands, Car existing) {
        JComboBox<BrandItem> brand = new JComboBox<>(brands.stream().map(BrandItem::new).toArray(BrandItem[]::new));
        JTextField model = new JTextField(existing == null ? "" : existing.model());
        JTextField trim = new JTextField(existing == null ? "" : existing.trimLevel());
        JTextField price = new JTextField(existing == null ? "" : existing.price().toPlainString());
        if (existing != null) {
            for (int i = 0; i < brand.getItemCount(); i++) {
                if (brand.getItemAt(i).brand().id().equals(existing.brandId())) {
                    brand.setSelectedIndex(i);
                    break;
                }
            }
        }
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        panel.add(new JLabel("Марка"));
        panel.add(brand);
        panel.add(new JLabel("Модель"));
        panel.add(model);
        panel.add(new JLabel("Комплектация"));
        panel.add(trim);
        panel.add(new JLabel("Цена"));
        panel.add(price);
        int result = JOptionPane.showConfirmDialog(parent, panel,
                existing == null ? "Добавить автомобиль" : "Изменить автомобиль",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) {
            return null;
        }
        BrandItem selected = (BrandItem) brand.getSelectedItem();
        return new CarForm(selected.brand().id(), model.getText(), trim.getText(),
                new BigDecimal(price.getText().trim()), existing == null ? CarStatus.AVAILABLE : existing.status());
    }

    private record BrandItem(Brand brand) {
        @Override
        public String toString() {
            return brand.name();
        }
    }
}

