package app;

import dao.DatabaseInitializer;
import gui.LoginFrame;
import util.Ui;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        Ui.installTheme();
        SwingUtilities.invokeLater(() -> {
            try {
                DatabaseInitializer.initialize();
                new LoginFrame().setVisible(true);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(null,
                        "Could not initialize the application database.\n\n" + ex.getMessage()
                                + "\n\nCheck that MySQL is running, the database exists, and DB_PASSWORD is configured.",
                        "Database setup required", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
