package gui;

import model.User;
import java.util.List;

public class UserDashboard extends WorkspaceFrame {
    public UserDashboard(User user) {
        super(user, "USER", List.of(
                new MenuItem("dashboard", "▦", "Dashboard"),
                new MenuItem("goals", "◎", "Goals"),
                new MenuItem("calendar", "◷", "Calendar"),
                new MenuItem("reports", "▤", "Reports"),
                new MenuItem("account", "○", "Account")
        ));
        addPage("dashboard", new DashboardHomePanel(user, false));
        addPage("goals", new GoalFrame(user));
        addPage("calendar", new TimeTrackingFrame(user));
        addPage("reports", new ProgressFrame(user));
        addPage("account", new AccountPanel(user));
        showPage("dashboard");
    }
}
