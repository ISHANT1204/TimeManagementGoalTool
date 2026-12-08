package gui;

import model.User;
import util.Ui;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AccountPanel extends JPanel {
    public AccountPanel(User user) {
        setLayout(new BorderLayout());
        setBackground(Ui.BG);
        setBorder(new EmptyBorder(26, 28, 26, 28));
        JPanel card = Ui.whiteCard("Account information", "Your signed-in project account details.");
        JPanel details = new JPanel(new GridLayout(3, 2, 12, 16));
        details.setOpaque(false);
        addDetail(details, "DISPLAY NAME", user.getName());
        addDetail(details, "EMAIL ADDRESS", user.getEmail());
        addDetail(details, "ACCOUNT ROLE", user.getRole());
        card.add(details, BorderLayout.CENTER);
        add(card, BorderLayout.NORTH);
    }

    private void addDetail(JPanel panel, String label, String value) {
        JLabel key = new JLabel(label);
        key.setFont(new Font("Segoe UI", Font.BOLD, 10));
        key.setForeground(Ui.MUTED);
        JLabel data = new JLabel(value == null ? "—" : value);
        data.setFont(new Font("Segoe UI", Font.BOLD, 15));
        data.setForeground(Ui.NAVY);
        panel.add(key);
        panel.add(data);
    }
}
