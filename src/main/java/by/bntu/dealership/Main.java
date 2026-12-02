package by.bntu.dealership;

import by.bntu.dealership.config.ApplicationContext;
import by.bntu.dealership.config.LoggingConfigurator;
import by.bntu.dealership.dto.Session;
import by.bntu.dealership.ui.LoginDialog;
import by.bntu.dealership.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) {
        LoggingConfigurator.configure();
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Не удалось применить системное оформление", e);
        }
        ApplicationContext context = ApplicationContext.create();
        Runtime.getRuntime().addShutdownHook(new Thread(context::close, "application-shutdown"));
        SwingUtilities.invokeLater(() -> {
            Session session = LoginDialog.show(null, context.controller());
            if (session == null) {
                context.close();
                return;
            }
            new MainFrame(context.controller(), session, context::close).setVisible(true);
        });
    }
}

