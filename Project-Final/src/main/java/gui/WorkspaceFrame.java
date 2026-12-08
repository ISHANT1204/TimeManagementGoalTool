package gui;

import model.User;
import util.Ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Shared AchieveFlow-style shell for User and Admin workspaces. */
public abstract class WorkspaceFrame extends JFrame {
    public static final class MenuItem {
        public final String key;
        public final String glyph;
        public final String label;
        public MenuItem(String key, String glyph, String label) {
            this.key = key;
            this.glyph = glyph;
            this.label = label;
        }
    }

    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageHost = new JPanel(pageLayout);
    private final JLabel pageTitle = new JLabel("Dashboard");
    private final Map<String, JButton> navigation = new LinkedHashMap<>();
    private final Map<String, String> pageTitles = new LinkedHashMap<>();
    private final Map<String, JPanel> pages = new LinkedHashMap<>();
    private String selectedKey;

    protected WorkspaceFrame(User user, String roleTitle, List<MenuItem> menuItems) {
        setTitle("AchieveFlow | Time Management and Goal Setting Tool");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1320, 820);
        setMinimumSize(new Dimension(1080, 700));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BG);
        root.add(buildSidebar(user, roleTitle, menuItems), BorderLayout.WEST);
        root.add(buildMainArea(user, roleTitle), BorderLayout.CENTER);
        setContentPane(root);
    }

    private JPanel buildSidebar(User user, String roleTitle, List<MenuItem> items) {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(Ui.SIDEBAR);
        sidebar.setPreferredSize(new Dimension(224, 700));
        sidebar.setBorder(new EmptyBorder(22, 15, 17, 15));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel brand = new JLabel("◈  AchieveFlow");
        brand.setFont(new Font("Segoe UI", Font.BOLD, 21));
        brand.setForeground(Color.WHITE);
        brand.setBorder(new EmptyBorder(4, 9, 2, 0));
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel strap = new JLabel("TIME & GOAL MANAGEMENT");
        strap.setFont(new Font("Segoe UI", Font.BOLD, 9));
        strap.setForeground(new Color(144, 183, 190));
        strap.setBorder(new EmptyBorder(4, 11, 29, 0));
        strap.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(brand);
        sidebar.add(strap);

        JLabel section = new JLabel("WORKSPACE");
        section.setFont(new Font("Segoe UI", Font.BOLD, 10));
        section.setForeground(new Color(144, 183, 190));
        section.setBorder(new EmptyBorder(0, 10, 9, 0));
        section.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(section);

        for (MenuItem item : items) {
            JButton button = Ui.navigationButton(item.glyph, item.label, false);
            button.addActionListener(e -> showPage(item.key));
            navigation.put(item.key, button);
            pageTitles.put(item.key, item.label);
            sidebar.add(button);
            sidebar.add(Box.createVerticalStrut(5));
        }

        sidebar.add(Box.createVerticalGlue());
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(58, 93, 103));
        separator.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        sidebar.add(separator);
        sidebar.add(Box.createVerticalStrut(14));

        JLabel signedIn = new JLabel(user.getName());
        signedIn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        signedIn.setForeground(Color.WHITE);
        signedIn.setBorder(new EmptyBorder(0, 9, 3, 0));
        signedIn.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel email = new JLabel(user.getEmail());
        email.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        email.setForeground(new Color(177, 201, 207));
        email.setBorder(new EmptyBorder(0, 9, 12, 0));
        email.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton logout = Ui.navigationButton("↪", "Log out", false);
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        sidebar.add(signedIn);
        sidebar.add(email);
        sidebar.add(logout);
        return sidebar;
    }

    private JPanel buildMainArea(User user, String roleTitle) {
        JPanel main = new JPanel(new BorderLayout());
        main.setBackground(Ui.BG);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(Color.WHITE);
        top.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Ui.BORDER),
                new EmptyBorder(16, 26, 16, 26)));
        pageTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        pageTitle.setForeground(Ui.NAVY);
        JLabel profile = new JLabel(roleTitle + "   ·   " + user.getName());
        profile.setFont(new Font("Segoe UI", Font.BOLD, 11));
        profile.setForeground(Ui.TEAL);
        profile.setBorder(new EmptyBorder(7, 12, 7, 12));
        profile.setOpaque(true);
        profile.setBackground(new Color(231, 244, 243));
        top.add(pageTitle, BorderLayout.WEST);
        top.add(profile, BorderLayout.EAST);

        pageHost.setBackground(Ui.BG);
        main.add(top, BorderLayout.NORTH);
        main.add(pageHost, BorderLayout.CENTER);
        return main;
    }

    protected final void addPage(String key, JPanel page) {
        page.setBackground(Ui.BG);
        pages.put(key, page);
        pageHost.add(page, key);
    }

    protected final void showPage(String key) {
        if (!pageTitles.containsKey(key)) return;
        selectedKey = key;
        pageLayout.show(pageHost, key);
        pageTitle.setText(pageTitles.get(key));
        for (Map.Entry<String, JButton> item : navigation.entrySet()) {
            JButton button = item.getValue();
            boolean selected = item.getKey().equals(key);
            button.setBackground(selected ? Ui.SIDEBAR_ACTIVE : Ui.SIDEBAR);
            button.setForeground(selected ? Color.WHITE : new Color(202, 220, 224));
        }
        if (pages.get(key) instanceof DashboardHomePanel home) {
            home.refreshDashboard();
        }
        pageHost.revalidate();
        pageHost.repaint();
    }

    protected final String getSelectedKey() { return selectedKey; }
}
