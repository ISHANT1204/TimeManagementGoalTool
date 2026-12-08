package gui;

import dao.GoalDAO;
import model.Goal;
import model.TimeEntry;
import model.User;
import service.TimeTrackingService;
import util.Ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.List;

/** Records actual work sessions and displays those records in a weekly calendar. */
public class TimeTrackingFrame extends JPanel {
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final DateTimeFormatter SHORT_TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final User user;
    private final JComboBox<GoalChoice> goalCombo = new JComboBox<>();
    private final JTextField startField = new JTextField(
            LocalDateTime.now().withSecond(0).withNano(0).format(FORMAT), 16);
    private final JTextField endField = new JTextField(
            LocalDateTime.now().withSecond(0).withNano(0).plusHours(1).format(FORMAT), 16);

    private final DefaultTableModel recordModel = new DefaultTableModel(
            new Object[]{"Goal", "Start", "End", "Duration"}, 0) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable recordTable = new JTable(recordModel);

    private final DefaultTableModel calendarModel;
    private final JTable calendarTable;
    private final GoalDAO goalDAO = new GoalDAO();
    private final TimeTrackingService service = new TimeTrackingService();

    public TimeTrackingFrame(User user) {
        this.user = user;
        setLayout(new BorderLayout());
        setBackground(Ui.BG);

        LocalDate monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate sunday = monday.plusDays(6);
        Object[] columns = new Object[8];
        columns[0] = "TIME";
        for (int i = 0; i < 7; i++) {
            LocalDate day = monday.plusDays(i);
            columns[i + 1] = day.getDayOfWeek().toString().substring(0, 3) + "  " + day.getDayOfMonth();
        }
        calendarModel = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        calendarTable = new JTable(calendarModel);

        JPanel page = Ui.page("Calendar & time tracking",
                "Record actual work sessions and review them in a weekly calendar.");

        JPanel content = new JPanel(new BorderLayout(0, 12));
        content.setOpaque(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Ui.BORDER), new EmptyBorder(12, 14, 12, 14)));
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 7, 5, 7);
        c.fill = GridBagConstraints.HORIZONTAL;
        addField(form, c, 0, "Goal", goalCombo);
        addField(form, c, 1, "Start (YYYY-MM-DD HH:MM)", startField);
        addField(form, c, 2, "End (YYYY-MM-DD HH:MM)", endField);
        JButton save = Ui.button("Save session");
        c.gridx = 1;
        c.gridy = 3;
        c.anchor = GridBagConstraints.WEST;
        c.weightx = 0;
        form.add(save, c);
        content.add(form, BorderLayout.NORTH);

        Ui.styleTable(recordTable);
        recordTable.setRowHeight(34);
        Ui.styleTable(calendarTable);
        calendarTable.setRowHeight(54);
        calendarTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        calendarTable.getColumnModel().getColumn(0).setPreferredWidth(76);
        for (int i = 1; i <= 7; i++) calendarTable.getColumnModel().getColumn(i).setPreferredWidth(120);
        calendarTable.setDefaultRenderer(Object.class, new CalendarCellRenderer());

        JScrollPane weekScroll = new JScrollPane(calendarTable);
        weekScroll.getViewport().setBackground(Color.WHITE);
        JScrollPane recordsScroll = new JScrollPane(recordTable);
        recordsScroll.getViewport().setBackground(Color.WHITE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabs.addTab("Week view  ·  " + monday + " to " + sunday, weekScroll);
        tabs.addTab("All time entries", recordsScroll);
        content.add(tabs, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        footer.setOpaque(false);
        JButton refresh = Ui.secondaryButton("Refresh records");
        footer.add(refresh);
        JPanel mainContent = new JPanel(new BorderLayout(0, 12));
        mainContent.setOpaque(false);
        mainContent.add(content, BorderLayout.CENTER);
        mainContent.add(footer, BorderLayout.SOUTH);
        page.add(mainContent, BorderLayout.CENTER);
        add(page, BorderLayout.CENTER);

        save.addActionListener(e -> saveEntry());
        refresh.addActionListener(e -> loadEntries());
        loadGoals();
        loadEntries();
    }

    private void addField(JPanel panel, GridBagConstraints c, int row, String label, JComponent field) {
        c.gridx = 0;
        c.gridy = row;
        c.weightx = 0;
        panel.add(new JLabel(label), c);
        c.gridx = 1;
        c.weightx = 1;
        panel.add(field, c);
    }

    private void loadGoals() {
        goalCombo.removeAllItems();
        try {
            List<Goal> goals = goalDAO.findByUser(user.getUserId());
            for (Goal goal : goals) goalCombo.addItem(new GoalChoice(goal));
        } catch (Exception ex) {
            Ui.showError(this, ex);
        }
    }

    private void saveEntry() {
        GoalChoice choice = (GoalChoice) goalCombo.getSelectedItem();
        if (choice == null) {
            JOptionPane.showMessageDialog(this, "Create a goal before recording time.");
            return;
        }
        try {
            LocalDateTime start = LocalDateTime.parse(startField.getText().trim(), FORMAT);
            LocalDateTime end = LocalDateTime.parse(endField.getText().trim(), FORMAT);
            TimeEntry entry = new TimeEntry(0, choice.goal.getGoalId(), choice.goal.getTitle(), start, end, 0);
            service.record(entry);
            JOptionPane.showMessageDialog(this,
                    "Time entry saved. Duration: " + entry.getDurationMinutes() + " minutes.");
            loadEntries();
        } catch (Exception ex) {
            Ui.showError(this, ex);
        }
    }

    private void loadEntries() {
        recordModel.setRowCount(0);
        calendarModel.setRowCount(0);
        for (int hour = 6; hour <= 22; hour++) {
            Object[] row = new Object[8];
            row[0] = String.format("%02d:00", hour);
            for (int i = 1; i < row.length; i++) row[i] = "";
            calendarModel.addRow(row);
        }

        try {
            List<TimeEntry> entries = service.getEntries(user.getUserId());
            LocalDate monday = LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
            LocalDate nextMonday = monday.plusDays(7);
            List<List<StringBuilder>> cells = createCalendarCells();

            for (TimeEntry entry : entries) {
                recordModel.addRow(new Object[]{entry.getGoalTitle(), entry.getStartTime().format(FORMAT),
                        entry.getEndTime().format(FORMAT), entry.getDurationMinutes() + " min"});

                LocalDate date = entry.getStartTime().toLocalDate();
                if (date.isBefore(monday) || !date.isBefore(nextMonday)) continue;
                int dayColumn = date.getDayOfWeek().getValue(); // Monday = 1, Sunday = 7
                int hourRow = entry.getStartTime().getHour() - 6;
                if (hourRow < 0 || hourRow >= calendarModel.getRowCount()) continue;
                StringBuilder cell = cells.get(hourRow).get(dayColumn - 1);
                if (cell.length() > 0) cell.append("\n");
                cell.append(entry.getStartTime().format(SHORT_TIME)).append("  ")
                        .append(entry.getGoalTitle());
            }

            for (int row = 0; row < cells.size(); row++) {
                for (int day = 0; day < 7; day++) {
                    calendarModel.setValueAt(cells.get(row).get(day).toString(), row, day + 1);
                }
            }
            if (entries.isEmpty()) {
                recordModel.addRow(new Object[]{"No time entries yet", "—", "—", "—"});
            }
        } catch (Exception ex) {
            Ui.showError(this, ex);
        }
    }

    private List<List<StringBuilder>> createCalendarCells() {
        List<List<StringBuilder>> cells = new ArrayList<>();
        for (int row = 0; row < 17; row++) {
            List<StringBuilder> dayCells = new ArrayList<>();
            for (int day = 0; day < 7; day++) dayCells.add(new StringBuilder());
            cells.add(dayCells);
        }
        return cells;
    }

    private static class GoalChoice {
        private final Goal goal;
        private GoalChoice(Goal goal) { this.goal = goal; }
        @Override public String toString() { return goal.getTitle() + " (target: " + goal.getTarget() + " h)"; }
    }

    private static class CalendarCellRenderer extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                boolean focused, int row, int column) {
            super.getTableCellRendererComponent(table, value, selected, focused, row, column);
            setFont(new Font("Segoe UI", column == 0 ? Font.BOLD : Font.PLAIN, 10));
            setVerticalAlignment(SwingConstants.TOP);
            setHorizontalAlignment(column == 0 ? SwingConstants.CENTER : SwingConstants.LEFT);
            setBorder(new EmptyBorder(7, 6, 5, 6));
            setForeground(column == 0 ? Ui.NAVY : Ui.TEXT);
            setBackground(selected ? new Color(229, 240, 249) : (column == 0 ? new Color(241, 245, 249) : Color.WHITE));
            return this;
        }
    }
}
