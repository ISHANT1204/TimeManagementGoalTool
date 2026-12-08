package gui;

import dao.UserDAO;
import model.User;
import util.Ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final JTextField emailField = new JTextField("user@gmail.com");
    private final JPasswordField passwordField = new JPasswordField("user123");
    private final JButton loginButton = Ui.button("Sign in");

    public LoginFrame() {
        setTitle("Time Management and Goal Setting Tool");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(560, 455);
        setMinimumSize(new Dimension(500,420));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Ui.BG);
        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(new EmptyBorder(30,38,28,38));
        card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(420,355));

        JLabel title = new JLabel("Welcome back");
        title.setFont(new Font("Segoe UI",Font.BOLD,27));
        title.setForeground(Ui.NAVY);
        JLabel subtitle = new JLabel("Sign in to manage your goals and time");
        subtitle.setForeground(new Color(105,115,127));
        subtitle.setFont(new Font("Segoe UI",Font.PLAIN,13));

        card.add(title); card.add(Box.createVerticalStrut(5)); card.add(subtitle);
        card.add(Box.createVerticalStrut(25));
        card.add(label("Email address")); card.add(Box.createVerticalStrut(6));
        styleField(emailField); card.add(emailField);
        card.add(Box.createVerticalStrut(15));
        card.add(label("Password")); card.add(Box.createVerticalStrut(6));
        styleField(passwordField); card.add(passwordField);
        card.add(Box.createVerticalStrut(22));
        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));
        card.add(loginButton);
        card.add(Box.createVerticalStrut(14));
        JLabel demo = new JLabel("<html><div style='line-height:150%'>User demo: <b>user@gmail.com</b> / user123<br>Admin demo: <b>admin@gmail.com</b> / admin123</div></html>");
        demo.setFont(new Font("Segoe UI",Font.PLAIN,11));
        demo.setForeground(new Color(105,115,127));
        card.add(demo);
        root.add(card);
        setContentPane(root);

        loginButton.addActionListener(e -> login());
        passwordField.addActionListener(e -> login());
    }

    private JLabel label(String text) {
        JLabel l = new JLabel(text); l.setFont(new Font("Segoe UI",Font.BOLD,12)); l.setForeground(Ui.TEXT); return l;
    }
    private void styleField(JComponent field) {
        field.setFont(new Font("Segoe UI",Font.PLAIN,14));
        field.setPreferredSize(new Dimension(300,38));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE,38));
        field.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(new Color(210,218,226)),new EmptyBorder(7,10,7,10)));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private void login() {
        String email = emailField.getText().trim();
        String password = new String(passwordField.getPassword());
        if (email.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,"Enter both email and password."); return;
        }
        loginButton.setEnabled(false);
        loginButton.setText("Signing in...");
        new SwingWorker<User,Void>() {
            private Exception failure;
            @Override protected User doInBackground() {
                try { return new UserDAO().authenticate(email,password); }
                catch (Exception ex) { failure=ex; return null; }
            }
            @Override protected void done() {
                loginButton.setEnabled(true); loginButton.setText("Sign in");
                try {
                    User user=get();
                    if (failure!=null) { Ui.showError(LoginFrame.this,failure); return; }
                    if (user==null) {
                        JOptionPane.showMessageDialog(LoginFrame.this,"Email or password is incorrect.","Login failed",JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    dispose();
                    if ("ADMIN".equalsIgnoreCase(user.getRole())) new AdminDashboard(user).setVisible(true);
                    else new UserDashboard(user).setVisible(true);
                } catch (Exception ex) { Ui.showError(LoginFrame.this,ex); }
            }
        }.execute();
    }
}
