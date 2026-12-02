package by.bntu.dealership.ui;

import by.bntu.dealership.controller.DealershipController;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.exception.DealershipException;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.GridLayout;

public final class LoginDialog {
    private LoginDialog() {
    }

    public static Session show(Component parent, DealershipController controller) {
        JTextField username = new JTextField("admin");
        JPasswordField password = new JPasswordField();
        JPanel panel = new JPanel(new GridLayout(0, 1, 4, 4));
        panel.add(new JLabel("Логин"));
        panel.add(username);
        panel.add(new JLabel("Пароль"));
        panel.add(password);
        while (true) {
            int result = JOptionPane.showConfirmDialog(parent, panel, "Авторизация",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) {
                return null;
            }
            try {
                return controller.login(username.getText(), password.getPassword());
            } catch (DealershipException e) {
                JOptionPane.showMessageDialog(parent, e.getMessage(), "Ошибка", JOptionPane.ERROR_MESSAGE);
                password.setText("");
            }
        }
    }
}

