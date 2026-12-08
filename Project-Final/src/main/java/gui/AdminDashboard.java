package gui;

import model.User;
import java.util.List;

public class AdminDashboard extends WorkspaceFrame {
    public AdminDashboard(User admin) {
        super(admin, "ADMIN", List.of(
                new MenuItem("dashboard", "▦", "Dashboard"),
                new MenuItem("users", "♙", "User management"),
                new MenuItem("settings", "⚙", "Goal settings"),
                new MenuItem("usage", "▤", "System usage"),
                new MenuItem("account", "○", "Account")
        ));
        addPage("dashboard", new DashboardHomePanel(admin, true));
        addPage("users", new ManageUsersFrame(admin));
        addPage("settings", new GoalSettingsFrame());
        addPage("usage", new SystemUsageFrame());
        addPage("account", new AccountPanel(admin));
        showPage("dashboard");
    }
}
