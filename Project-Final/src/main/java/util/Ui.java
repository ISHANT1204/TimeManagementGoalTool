package util;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Shared visual styling for the application. Uses only the Java Swing API. */
public final class Ui {
    public static final Color NAVY = new Color(24, 43, 70);
    public static final Color BLUE = new Color(48, 103, 190);
    public static final Color BLUE_HOVER = new Color(39, 88, 166);
    public static final Color TEAL = new Color(34, 139, 137);
    public static final Color BG = new Color(244, 247, 251);
    public static final Color TEXT = new Color(38, 49, 65);
    public static final Color MUTED = new Color(104, 116, 132);
    public static final Color BORDER = new Color(225, 231, 239);
    private static final Font BODY = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font HEADING = new Font("Segoe UI", Font.BOLD, 24);


    public static final Color SIDEBAR = new Color(19, 57, 70);
    public static final Color SIDEBAR_ACTIVE = new Color(39, 91, 105);
    public static final Color SIDEBAR_TEXT = new Color(220, 234, 237);

    public static JButton navigationButton(String glyph, String text, boolean selected) {
        JButton button = new JButton("  " + glyph + "   " + text);
        button.setUI(new BasicButtonUI());
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setForeground(selected ? Color.WHITE : new Color(202, 220, 224));
        button.setBackground(selected ? SIDEBAR_ACTIVE : SIDEBAR);
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(12, 13, 12, 10));
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45));
        button.setPreferredSize(new Dimension(205, 45));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        return button;
    }

    public static JPanel metricCard(String title, String value, String note, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 7));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(17, 19, 17, 19)));
        JLabel label = new JLabel(title.toUpperCase());
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(MUTED);
        JLabel number = new JLabel(value);
        number.setFont(new Font("Segoe UI", Font.BOLD, 27));
        number.setForeground(accent);
        JLabel detail = new JLabel(note);
        detail.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        detail.setForeground(MUTED);
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(label);
        text.add(Box.createVerticalStrut(4));
        text.add(number);
        text.add(Box.createVerticalStrut(2));
        text.add(detail);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    public static JPanel whiteCard(String title, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), new EmptyBorder(17, 18, 17, 18)));
        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setForeground(NAVY);
        heading.add(titleLabel);
        if (subtitle != null && !subtitle.isBlank()) {
            JLabel sub = new JLabel(subtitle);
            sub.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            sub.setForeground(MUTED);
            heading.add(Box.createVerticalStrut(3));
            heading.add(sub);
        }
        card.add(heading, BorderLayout.NORTH);
        return card;
    }

    private Ui() { }

    public static void installTheme() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Swing's default look and feel remains available as a fallback.
        }
        UIManager.put("Label.font", BODY);
        UIManager.put("Button.font", new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("TextField.font", BODY);
        UIManager.put("PasswordField.font", BODY);
        UIManager.put("Table.font", BODY);
        UIManager.put("TableHeader.font", new Font("Segoe UI", Font.BOLD, 13));
        UIManager.put("OptionPane.messageFont", BODY);
        UIManager.put("OptionPane.buttonFont", new Font("Segoe UI", Font.BOLD, 13));
    }

    /** A button whose fill and text are painted consistently across Windows look-and-feels. */
    public static JButton button(String text) {
        return new PaintedButton(text, BLUE, BLUE_HOVER, new Color(31, 75, 146), Color.WHITE);
    }

    public static JButton secondaryButton(String text) {
        return new PaintedButton(text, new Color(231, 237, 245), new Color(220, 229, 240),
                new Color(207, 219, 234), NAVY);
    }

    /** Compact header used by the role dashboards. */
    public static JPanel dashboardHeader(String eyebrow, String title, String subtitle, String role) {
        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBackground(NAVY);
        header.setBorder(new EmptyBorder(22, 34, 23, 34));

        JPanel copy = new JPanel();
        copy.setOpaque(false);
        copy.setLayout(new BoxLayout(copy, BoxLayout.Y_AXIS));

        JLabel small = new JLabel(eyebrow.toUpperCase());
        small.setFont(new Font("Segoe UI", Font.BOLD, 11));
        small.setForeground(new Color(151, 197, 215));

        JLabel heading = new JLabel(title);
        heading.setFont(HEADING);
        heading.setForeground(Color.WHITE);

        JLabel description = new JLabel(subtitle);
        description.setFont(BODY);
        description.setForeground(new Color(216, 225, 237));

        copy.add(small);
        copy.add(Box.createVerticalStrut(6));
        copy.add(heading);
        copy.add(Box.createVerticalStrut(5));
        copy.add(description);
        header.add(copy, BorderLayout.CENTER);

        JLabel badge = new JLabel(role.toUpperCase(), SwingConstants.CENTER);
        badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        badge.setForeground(Color.WHITE);
        badge.setOpaque(true);
        badge.setBackground(new Color(53, 78, 112));
        badge.setBorder(new EmptyBorder(8, 14, 8, 14));
        badge.setPreferredSize(new Dimension(90, 32));
        header.add(badge, BorderLayout.EAST);
        return header;
    }

    /** Creates a consistent action card for the Admin and User dashboards. */
    public static JPanel dashboardCard(String number, String category, String title,
                                       String description, String actionText,
                                       Color accent, Runnable action) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1),
                new EmptyBorder(0, 0, 0, 0)));
        card.setPreferredSize(new Dimension(290, 260));
        card.setMinimumSize(new Dimension(220, 245));
        card.setMaximumSize(new Dimension(520, 270));

        JPanel accentBar = new JPanel();
        accentBar.setBackground(accent);
        accentBar.setPreferredSize(new Dimension(10, 5));
        card.add(accentBar, BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(20, 20, 20, 20));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel index = new JLabel(number + "   /   " + category.toUpperCase());
        index.setFont(new Font("Segoe UI", Font.BOLD, 10));
        index.setForeground(accent);
        index.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel heading = new JLabel(title);
        heading.setFont(new Font("Segoe UI", Font.BOLD, 19));
        heading.setForeground(NAVY);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel detail = new JLabel("<html><div style='width:210px; line-height:150%'>"
                + escapeHtml(description) + "</div></html>");
        detail.setFont(BODY);
        detail.setForeground(MUTED);
        detail.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton actionButton = button(actionText);
        actionButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 43));
        actionButton.addActionListener(e -> action.run());

        content.add(index);
        content.add(Box.createVerticalStrut(15));
        content.add(heading);
        content.add(Box.createVerticalStrut(10));
        content.add(detail);
        content.add(Box.createVerticalGlue());
        content.add(actionButton);
        card.add(content, BorderLayout.CENTER);
        return card;
    }

    private static String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    public static JPanel page(String title, String subtitle) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBackground(BG);
        panel.setBorder(new EmptyBorder(22, 24, 22, 24));

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(new BoxLayout(heading, BoxLayout.Y_AXIS));
        JLabel h = new JLabel(title);
        h.setFont(HEADING);
        h.setForeground(NAVY);
        JLabel sub = new JLabel(subtitle);
        sub.setFont(BODY);
        sub.setForeground(MUTED);
        heading.add(h);
        heading.add(Box.createVerticalStrut(5));
        heading.add(sub);
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    public static void showError(Component parent, Exception ex) {
        String message = ex.getMessage() == null
                ? ex.getClass().getSimpleName() : ex.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Operation failed", JOptionPane.ERROR_MESSAGE);
    }

    public static void styleTable(JTable table) {
        table.setRowHeight(32);
        table.setFont(BODY);
        table.setForeground(TEXT);
        table.setBackground(Color.WHITE);
        table.setSelectionBackground(new Color(218, 232, 248));
        table.setSelectionForeground(NAVY);
        table.setGridColor(BORDER);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setForeground(NAVY);
        header.setBackground(new Color(237, 242, 248));
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 36));
    }

    private static final class PaintedButton extends JButton {
        private final Color normal;
        private final Color hover;
        private final Color pressed;

        private PaintedButton(String text, Color normal, Color hover, Color pressed, Color foreground) {
            super(text);
            this.normal = normal;
            this.hover = hover;
            this.pressed = pressed;
            setUI(new BasicButtonUI());
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(foreground);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(new EmptyBorder(11, 17, 11, 17));
            setPreferredSize(new Dimension(130, 42));
            setMinimumSize(new Dimension(90, 38));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { repaint(); }
                @Override public void mouseExited(MouseEvent e) { repaint(); }
            });
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g2 = (Graphics2D) graphics.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = !isEnabled() ? new Color(190, 198, 208)
                    : getModel().isPressed() ? pressed
                    : getModel().isRollover() ? hover : normal;
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(graphics);
        }
    }
}
