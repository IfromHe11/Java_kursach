package by.bntu.dealership.ui;

import by.bntu.dealership.controller.DealershipController;
import by.bntu.dealership.dto.AnalyticsRow;
import by.bntu.dealership.dto.CarForm;
import by.bntu.dealership.dto.CarSearchCriteria;
import by.bntu.dealership.dto.SaleReceipt;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.model.Car;
import by.bntu.dealership.model.CarStatus;
import by.bntu.dealership.model.ReportType;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class MainFrame extends JFrame {
    private final DealershipController controller;
    private final Session session;
    private final CarTableModel carModel = new CarTableModel();
    private final JTable carTable = new JTable(carModel);
    private final JTextField search = new JTextField(18);
    private final JComboBox<Object> status = new JComboBox<>(new Object[]{"Все", CarStatus.AVAILABLE, CarStatus.TEST_DRIVE, CarStatus.SOLD});
    private final JTextField minPrice = new JTextField(8);
    private final JTextField maxPrice = new JTextField(8);
    private final JComboBox<String> sort = new JComboBox<>(new String[]{"brand", "model", "price", "status", "updatedAt"});
    private final JComboBox<ReportType> reportType = new JComboBox<>(ReportType.values());
    private final DefaultTableModel reportModel = new DefaultTableModel(new String[]{"Показатель", "Количество", "Сумма"}, 0);

    public MainFrame(DealershipController controller, Session session, Runnable onClose) {
        super("Учет автомобилей в автосалоне — " + session.username() + " (" + session.role() + ")");
        this.controller = controller;
        this.session = session;
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                onClose.run();
                dispose();
            }
        });
        setContentPane(buildContent());
        setSize(1150, 700);
        setLocationRelativeTo(null);
        refreshCars();
        refreshReport();
    }

    private JPanel buildContent() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        JPanel cars = new JPanel(new BorderLayout(6, 6));
        cars.add(buildFilters(), BorderLayout.NORTH);
        cars.add(new JScrollPane(carTable), BorderLayout.CENTER);
        cars.add(buildActions(), BorderLayout.SOUTH);

        JPanel reports = new JPanel(new BorderLayout(6, 6));
        JPanel reportActions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton build = new JButton("Построить");
        build.addActionListener(e -> refreshReport());
        JButton export = new JButton("Экспорт CSV");
        export.addActionListener(e -> exportReport());
        reportActions.add(new JLabel("Отчет"));
        reportActions.add(reportType);
        reportActions.add(build);
        reportActions.add(export);
        reports.add(reportActions, BorderLayout.NORTH);
        reports.add(new JScrollPane(new JTable(reportModel)), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, cars, reports);
        split.setResizeWeight(0.68);
        root.add(split, BorderLayout.CENTER);
        return root;
    }

    private JPanel buildFilters() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton find = new JButton("Найти");
        find.addActionListener(e -> refreshCars());
        panel.add(new JLabel("Поиск"));
        panel.add(search);
        panel.add(new JLabel("Статус"));
        panel.add(status);
        panel.add(new JLabel("Цена от"));
        panel.add(minPrice);
        panel.add(new JLabel("до"));
        panel.add(maxPrice);
        panel.add(new JLabel("Сортировка"));
        panel.add(sort);
        panel.add(find);
        return panel;
    }

    private JPanel buildActions() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = button("Добавить", e -> addCar());
        JButton edit = button("Изменить", e -> editCar());
        JButton delete = button("Удалить", e -> deleteCar());
        delete.setEnabled(session.isAdmin());
        JButton sell = button("Продать", e -> sellCar());
        JButton start = button("Начать тест-драйв", e -> startTestDrive());
        JButton complete = button("Завершить тест-драйв", e -> completeTestDrive());
        panel.add(add);
        panel.add(edit);
        panel.add(delete);
        panel.add(sell);
        panel.add(start);
        panel.add(complete);
        return panel;
    }

    private JButton button(String text, java.awt.event.ActionListener listener) {
        JButton button = new JButton(text);
        button.addActionListener(listener);
        return button;
    }

    private void refreshCars() {
        runAsync(() -> controller.search(new CarSearchCriteria(
                search.getText(), selectedStatus(), decimalOrNull(minPrice.getText()), decimalOrNull(maxPrice.getText()),
                (String) sort.getSelectedItem(), true, 100, 0)), carModel::setCars);
    }

    private void addCar() {
        try {
            CarForm form = CarFormDialog.show(this, controller.brands(), null);
            if (form != null) {
                runAsync(() -> controller.createCar(session, form), ignored -> refreshCars());
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void editCar() {
        Car car = selectedCar();
        if (car == null) return;
        try {
            CarForm form = CarFormDialog.show(this, controller.brands(), car);
            if (form != null) {
                runAsync(() -> controller.updateCar(session, car.id(), form), ignored -> refreshCars());
            }
        } catch (RuntimeException e) {
            showError(e);
        }
    }

    private void deleteCar() {
        Car car = selectedCar();
        if (car == null) return;
        if (JOptionPane.showConfirmDialog(this, "Удалить выбранный автомобиль?", "Подтверждение",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
            runAsync(() -> { controller.deleteCar(session, car.id()); return null; }, ignored -> refreshCars());
        }
    }

    private void sellCar() {
        Car car = selectedCar();
        if (car == null) return;
        JTextField customer = new JTextField();
        JTextField price = new JTextField(car.price().toPlainString());
        JPanel panel = labeledPanel("Клиент", customer, "Цена продажи", price);
        if (JOptionPane.showConfirmDialog(this, panel, "Продажа", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            runAsync(() -> controller.sell(session, car.id(), customer.getText(), new BigDecimal(price.getText().trim())),
                    receipt -> { showReceipt(receipt); refreshCars(); refreshReport(); });
        }
    }

    private void startTestDrive() {
        Car car = selectedCar();
        if (car == null) return;
        JTextField customer = new JTextField();
        JTextField start = new JTextField(LocalDateTime.now().withSecond(0).withNano(0).toString());
        JTextField end = new JTextField(LocalDateTime.now().plusMinutes(30).withSecond(0).withNano(0).toString());
        JPanel panel = labeledPanel("Клиент", customer, "Начало (ISO)", start, "Окончание (ISO)", end);
        if (JOptionPane.showConfirmDialog(this, panel, "Тест-драйв", JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                LocalDateTime startsAt = LocalDateTime.parse(start.getText().trim());
                LocalDateTime endsAt = LocalDateTime.parse(end.getText().trim());
                runAsync(() -> controller.startTestDrive(session, car.id(), customer.getText(), startsAt, endsAt),
                        ignored -> refreshCars());
            } catch (DateTimeParseException e) {
                showError(new IllegalArgumentException("Дата и время должны быть в формате 2026-11-29T15:30"));
            }
        }
    }

    private void completeTestDrive() {
        Car car = selectedCar();
        if (car == null) return;
        runAsync(() -> { controller.completeTestDrive(session, car.id()); return null; }, ignored -> refreshCars());
    }

    private void refreshReport() {
        ReportType type = (ReportType) reportType.getSelectedItem();
        runAsync(() -> controller.report(session, type), this::showReport);
    }

    private void exportReport() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new java.io.File("report.csv"));
        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            Path destination = chooser.getSelectedFile().toPath();
            ReportType type = (ReportType) reportType.getSelectedItem();
            runAsync(() -> { controller.exportReport(session, type, destination); return null; },
                    ignored -> JOptionPane.showMessageDialog(this, "Отчет сохранен"));
        }
    }

    private void showReport(List<AnalyticsRow> rows) {
        reportModel.setRowCount(0);
        rows.forEach(row -> reportModel.addRow(new Object[]{row.label(), row.count(), row.amount()}));
    }

    private Car selectedCar() {
        int row = carTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Выберите автомобиль");
            return null;
        }
        return carModel.get(carTable.convertRowIndexToModel(row));
    }

    private CarStatus selectedStatus() {
        Object value = status.getSelectedItem();
        return value instanceof CarStatus carStatus ? carStatus : null;
    }

    private BigDecimal decimalOrNull(String value) {
        return value == null || value.isBlank() ? null : new BigDecimal(value.trim());
    }

    private JPanel labeledPanel(Object... labelAndFields) {
        JPanel panel = new JPanel(new GridLayout(0, 2, 6, 6));
        for (int i = 0; i < labelAndFields.length; i += 2) {
            panel.add(new JLabel(String.valueOf(labelAndFields[i])));
            panel.add((java.awt.Component) labelAndFields[i + 1]);
        }
        return panel;
    }

    private void showReceipt(SaleReceipt receipt) {
        JOptionPane.showMessageDialog(this,
                "Продажа №" + receipt.saleId() + "\n" + receipt.carDescription() + "\n" +
                        receipt.customerName() + "\n" + receipt.salePrice());
    }

    private <T> void runAsync(Callable<T> task, Consumer<T> onSuccess) {
        new SwingWorker<T, Void>() {
            @Override
            protected T doInBackground() throws Exception {
                return task.call();
            }

            @Override
            protected void done() {
                try {
                    onSuccess.accept(get());
                } catch (Exception e) {
                    Throwable cause = e.getCause() == null ? e : e.getCause();
                    showError(cause);
                }
            }
        }.execute();
    }

    private void showError(Throwable error) {
        JOptionPane.showMessageDialog(this, error.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
    }
}

