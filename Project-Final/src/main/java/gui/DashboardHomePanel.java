package gui;

import dao.GoalDAO;
import dao.TimeEntryDAO;
import dao.UserDAO;
import model.Goal;
import model.TimeEntry;
import model.User;
import util.Ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Home dashboard summaries are loaded from MySQL in the background. */
public class DashboardHomePanel extends JPanel {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd MMM, HH:mm");
    private final User user;
    private final boolean adminView;
    private final JLabel firstMetric = new JLabel("—");
    private final JLabel secondMetric = new JLabel("—");
    private final JLabel thirdMetric = new JLabel("—");
    private final JPanel goalsList = new JPanel();
    private final DefaultTableModel activityModel = new DefaultTableModel(
            new Object[]{"Goal / Account", "Date & time", "Duration"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable activityTable = new JTable(activityModel);
    private final JLabel greeting;

    public DashboardHomePanel(User user, boolean adminView) {
        this.user = user;
        this.adminView = adminView;
        setLayout(new BorderLayout(0, 18));
        setBackground(Ui.BG);
        setBorder(new EmptyBorder(24, 26, 24, 26));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        greeting = new JLabel("Good day, " + user.getName());
        greeting.setFont(new Font("Segoe UI", Font.BOLD, 23));
        greeting.setForeground(Ui.NAVY);
        JLabel subtitle = new JLabel(adminView
                ? "A quick overview of users and activity in the system."
                : "Here is a summary of your goals and recorded focus time.");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(Ui.MUTED);
        heading.add(greeting);
        heading.add(Box.createVerticalStrut(5));
        heading.add(subtitle);
        add(heading, BorderLayout.NORTH);

        JPanel body = new JPanel(new BorderLayout(0, 17));
        body.setOpaque(false);
        JPanel metrics = new JPanel(new GridLayout(1, 3, 14, 0));
        metrics.setOpaque(false);
        metrics.add(metric("TOTAL GOALS", firstMetric, "Your goal list", Ui.TEAL));
        metrics.add(metric(adminView ? "REGISTERED USERS" : "TIME TRACKED", secondMetric,
                adminView ? "All application accounts" : "Recorded hours", Ui.BLUE));
        metrics.add(metric(adminView ? "TIME ENTRIES" : "GOALS COMPLETED", thirdMetric,
                adminView ? "Saved work sessions" : "Targets reached", new Color(119, 98, 175)));
        body.add(metrics, BorderLayout.NORTH);

        JPanel lower = new JPanel(new GridLayout(1, 2, 14, 0));
        lower.setOpaque(false);
        JPanel goalCard = Ui.whiteCard(adminView ? "System overview" : "Goals & objectives",
                adminView ? "Current project data" : "Progress based on recorded time");
        goalsList.setOpaque(false);
        goalsList.setLayout(new BoxLayout(goalsList, BoxLayout.Y_AXIS));
        goalCard.add(new JScrollPane(goalsList), BorderLayout.CENTER);
        JPanel activityCard = Ui.whiteCard(adminView ? "Accounts" : "Recent time entries",
                adminView ? "Registered users" : "Your latest recorded sessions");
        Ui.styleTable(activityTable);
        activityCard.add(new JScrollPane(activityTable), BorderLayout.CENTER);
        lower.add(goalCard);
        lower.add(activityCard);
        body.add(lower, BorderLayout.CENTER);
        add(body, BorderLayout.CENTER);

    }

    public void refreshDashboard() {
        firstMetric.setText("…");
        secondMetric.setText("…");
        thirdMetric.setText("…");
        goalsList.removeAll();
        activityModel.setRowCount(0);
        loadData();
    }

    private JPanel metric(String title, JLabel value, String note, Color accent) {
        JPanel card = Ui.metricCard(title, "0", note, accent);
        JPanel content = (JPanel) card.getComponent(0);
        // The value in the shared card is replaced with the live label.
        Component[] parts = content.getComponents();
        if (parts.length >= 2 && parts[1] instanceof JLabel oldValue) {
            oldValue.setText("0");
            oldValue.setForeground(accent);
            oldValue.setFont(new Font("Segoe UI", Font.BOLD, 27));
            value.setText("0");
            value.setFont(oldValue.getFont());
            value.setForeground(accent);
            content.remove(oldValue);
            content.add(value, 1);
        }
        return card;
    }

    private void loadData() {
        new SwingWorker<HomeData, Void>() {
            @Override protected HomeData doInBackground() throws Exception {
                HomeData data = new HomeData();
                GoalDAO goalDAO = new GoalDAO();
                TimeEntryDAO entryDAO = new TimeEntryDAO();
                if (adminView) {
                    data.users = new UserDAO().findAll();
                    data.goals = goalDAO.findAll();
                    data.entryCount = entryDAO.countEntries();
                } else {
                    data.goals = goalDAO.findByUser(user.getUserId());
                    data.entries = entryDAO.findByUser(user.getUserId());
                    for (TimeEntry entry : data.entries) data.totalMinutes += entry.getDurationMinutes();
                    for (Goal goal : data.goals) {
                        int minutes = entryDAO.totalMinutesForGoal(goal.getGoalId());
                        double progress = goal.calculateProgress(minutes / 60.0);
                        if (progress >= 100.0) data.completedGoals++;
                        data.progressByGoal.add(new GoalProgress(goal, minutes, progress));
                    }
                }
                return data;
            }

            @Override protected void done() {
                try {
                    HomeData data = get();
                    if (adminView) {
                        firstMetric.setText(String.valueOf(data.goals.size()));
                        secondMetric.setText(String.valueOf(data.users.size()));
                        thirdMetric.setText(String.valueOf(data.entryCount));
                        showUsers(data.users);
                    } else {
                        firstMetric.setText(String.valueOf(data.goals.size()));
                        secondMetric.setText(String.format("%.1f h", data.totalMinutes / 60.0));
                        thirdMetric.setText(String.valueOf(data.completedGoals));
                        showGoals(data.progressByGoal);
                        showEntries(data.entries);
                    }
                } catch (Exception ex) {
                    Ui.showError(DashboardHomePanel.this, ex);
                }
            }
        }.execute();
    }

    private void showGoals(List<GoalProgress> items) {
        goalsList.removeAll();
        if (items.isEmpty()) {
            goalsList.add(emptyLabel("No goals yet. Open Goals to create your first goal."));
        } else {
            for (GoalProgress item : items) {
                JPanel row = new JPanel(new BorderLayout(7, 6));
                row.setOpaque(false);
                row.setBorder(new EmptyBorder(8, 3, 9, 3));
                JLabel title = new JLabel(item.goal.getTitle());
                title.setFont(new Font("Segoe UI", Font.BOLD, 12));
                title.setForeground(Ui.TEXT);
                JLabel percent = new JLabel(String.format("%.0f%%", item.progress));
                percent.setFont(new Font("Segoe UI", Font.BOLD, 11));
                percent.setForeground(Ui.TEAL);
                JPanel top = new JPanel(new BorderLayout());
                top.setOpaque(false);
                top.add(title, BorderLayout.WEST);
                top.add(percent, BorderLayout.EAST);
                JProgressBar bar = new JProgressBar(0, 100);
                bar.setValue((int)Math.round(item.progress));
                bar.setStringPainted(false);
                bar.setForeground(Ui.TEAL);
                bar.setBackground(new Color(232, 237, 242));
                bar.setBorderPainted(false);
                bar.setPreferredSize(new Dimension(100, 8));
                JLabel detail = new JLabel(String.format("%.1f of %.1f hours  ·  due %s",
                        item.minutes / 60.0, item.goal.getTarget(), item.goal.getDeadline()));
                detail.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                detail.setForeground(Ui.MUTED);
                row.add(top, BorderLayout.NORTH);
                row.add(bar, BorderLayout.CENTER);
                row.add(detail, BorderLayout.SOUTH);
                goalsList.add(row);
                goalsList.add(new JSeparator());
            }
        }
        goalsList.revalidate();
        goalsList.repaint();
    }

    private void showEntries(List<TimeEntry> entries) {
        activityModel.setRowCount(0);
        int limit = Math.min(12, entries.size());
        for (int i = 0; i < limit; i++) {
            TimeEntry entry = entries.get(i);
            activityModel.addRow(new Object[]{entry.getGoalTitle(), entry.getStartTime().format(DATE_FORMAT), entry.getDurationMinutes() + " min"});
        }
        if (entries.isEmpty()) activityModel.addRow(new Object[]{"No time entries yet", "—", "—"});
    }

    private void showUsers(List<User> users) {
        activityModel.setRowCount(0);
        for (int i = 0; i < Math.min(12, users.size()); i++) {
            User account = users.get(i);
            activityModel.addRow(new Object[]{account.getName(), account.getEmail(), account.getRole()});
        }
    }

    private JLabel emptyLabel(String text) {
        JLabel label = new JLabel("  " + text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(Ui.MUTED);
        label.setBorder(new EmptyBorder(18, 3, 18, 3));
        return label;
    }

    private static final class HomeData {
        List<Goal> goals = new ArrayList<>();
        List<TimeEntry> entries = new ArrayList<>();
        List<User> users = new ArrayList<>();
        List<GoalProgress> progressByGoal = new ArrayList<>();
        int totalMinutes;
        int completedGoals;
        int entryCount;
    }

    private static final class GoalProgress {
        final Goal goal;
        final int minutes;
        final double progress;
        GoalProgress(Goal goal, int minutes, double progress) {
            this.goal = goal;
            this.minutes = minutes;
            this.progress = progress;
        }
    }
}
