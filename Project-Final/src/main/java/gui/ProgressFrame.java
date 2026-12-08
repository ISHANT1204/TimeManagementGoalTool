package gui;

import dao.GoalDAO;
import dao.TimeEntryDAO;
import model.Goal;
import model.User;
import util.Ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Progress report with a tabular view and a small Java2D bar chart. */
public class ProgressFrame extends JPanel {
    private final User user;
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Goal", "Target (h)", "Time spent (h)", "Remaining (h)", "Progress", "Status"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JButton refresh = Ui.button("Refresh progress");
    private final JLabel summary = new JLabel("Progress is calculated from recorded time divided by each target.");
    private final ProgressChart chart = new ProgressChart();

    public ProgressFrame(User user) {
        this.user = user;
        setLayout(new BorderLayout());
        JPanel page = Ui.page("Analytics & reporting",
                "Compare target hours with the time you have recorded for each goal.");

        summary.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        summary.setForeground(Ui.MUTED);

        Ui.styleTable(table);
        JScrollPane tableScroll = new JScrollPane(table);
        tableScroll.getViewport().setBackground(Color.WHITE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabs.addTab("Progress details", tableScroll);
        JScrollPane chartScroll = new JScrollPane(chart);
        chartScroll.getViewport().setBackground(Color.WHITE);
        tabs.addTab("Visual overview", chartScroll);

        JPanel center = new JPanel(new BorderLayout(0, 12));
        center.setOpaque(false);
        center.add(summary, BorderLayout.NORTH);
        center.add(tabs, BorderLayout.CENTER);
        page.add(center, BorderLayout.CENTER);

        JPanel south = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        south.setOpaque(false);
        south.add(refresh);
        page.add(south, BorderLayout.SOUTH);
        add(page, BorderLayout.CENTER);

        refresh.addActionListener(e -> loadProgress());
        loadProgress();
    }

    private void loadProgress() {
        model.setRowCount(0);
        refresh.setEnabled(false);
        summary.setText("Loading your progress...");
        new SwingWorker<List<GoalProgress>, Void>() {
            @Override protected List<GoalProgress> doInBackground() throws Exception {
                List<GoalProgress> items = new ArrayList<>();
                List<Goal> goals = new GoalDAO().findByUser(user.getUserId());
                TimeEntryDAO dao = new TimeEntryDAO();
                for (Goal goal : goals) {
                    int minutes = dao.totalMinutesForGoal(goal.getGoalId());
                    double spent = minutes / 60.0;
                    double remaining = Math.max(0, goal.getTarget() - spent);
                    double progress = goal.calculateProgress(spent);
                    items.add(new GoalProgress(goal.getTitle(), goal.getTarget(), spent, remaining, progress,
                            progress >= 100 ? "COMPLETED" : goal.getStatus()));
                }
                return items;
            }

            @Override protected void done() {
                refresh.setEnabled(true);
                try {
                    List<GoalProgress> items = get();
                    double hours = 0;
                    int completed = 0;
                    for (GoalProgress item : items) {
                        hours += item.spent;
                        if (item.progress >= 100) completed++;
                        model.addRow(new Object[]{item.title, String.format("%.2f", item.target),
                                String.format("%.2f", item.spent), String.format("%.2f", item.remaining),
                                String.format("%.1f%%", item.progress), item.status});
                    }
                    summary.setText(items.size() + " goals  ·  " + String.format("%.1f hours tracked", hours)
                            + "  ·  " + completed + " completed");
                    if (items.isEmpty()) summary.setText("No goals yet. Create a goal and record time to see progress here.");
                    chart.setItems(items);
                } catch (Exception ex) {
                    Ui.showError(ProgressFrame.this, ex);
                }
            }
        }.execute();
    }

    private static final class GoalProgress {
        final String title;
        final double target;
        final double spent;
        final double remaining;
        final double progress;
        final String status;

        GoalProgress(String title, double target, double spent, double remaining, double progress, String status) {
            this.title = title;
            this.target = target;
            this.spent = spent;
            this.remaining = remaining;
            this.progress = progress;
            this.status = status;
        }
    }

    /** Simple horizontal goal-progress chart drawn with Java2D; no chart library is required. */
    private static final class ProgressChart extends JPanel {
        private List<GoalProgress> items = new ArrayList<>();

        ProgressChart() {
            setBackground(Color.WHITE);
            setPreferredSize(new Dimension(720, 420));
        }

        void setItems(List<GoalProgress> items) {
            this.items = new ArrayList<>(items);
            int height = Math.max(250, 80 + items.size() * 66);
            setPreferredSize(new Dimension(720, height));
            revalidate();
            repaint();
        }

        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g.setColor(Ui.NAVY);
            g.drawString("Goal completion", 24, 30);
            if (items.isEmpty()) {
                g.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                g.setColor(Ui.MUTED);
                g.drawString("No goal data to display yet.", 24, 65);
                g.dispose();
                return;
            }
            int y = 70;
            int barX = 230;
            int barWidth = Math.max(250, getWidth() - barX - 95);
            for (GoalProgress item : items) {
                g.setFont(new Font("Segoe UI", Font.BOLD, 12));
                g.setColor(Ui.TEXT);
                String title = item.title.length() > 27 ? item.title.substring(0, 24) + "..." : item.title;
                g.drawString(title, 24, y + 15);
                g.setColor(new Color(233, 238, 243));
                g.fillRoundRect(barX, y, barWidth, 18, 9, 9);
                int fill = (int) Math.round(barWidth * item.progress / 100.0);
                g.setColor(item.progress >= 100 ? Ui.TEAL : Ui.BLUE);
                if (fill > 0) g.fillRoundRect(barX, y, fill, 18, 9, 9);
                g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g.setColor(Ui.NAVY);
                g.drawString(String.format("%.0f%%", item.progress), barX + barWidth + 12, y + 14);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g.setColor(Ui.MUTED);
                g.drawString(String.format("%.1f of %.1f hours", item.spent, item.target), barX, y + 36);
                y += 66;
            }
            g.dispose();
        }
    }
}
