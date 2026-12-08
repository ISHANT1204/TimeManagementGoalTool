package dao;

import model.User;
import model.Admin;
import util.PasswordUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    public User authenticate(String email, String password) throws SQLException {
        String sql = "SELECT user_id,name,email,password,role FROM users WHERE email=?";
        int userId;
        String name;
        String userEmail;
        String role;
        String stored;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                userId = rs.getInt("user_id");
                name = rs.getString("name");
                userEmail = rs.getString("email");
                role = rs.getString("role");
                stored = rs.getString("password");
            }
        }

        boolean valid = PasswordUtil.verify(password, stored);
        // Upgrade records created by the earlier classroom version (plain text).
        if (!valid && stored != null && !stored.contains(":") && stored.equals(password)) {
            valid = true;
            updatePassword(userId, PasswordUtil.hash(password));
        }
        if (!valid) return null;
        if ("ADMIN".equalsIgnoreCase(role)) return new Admin(userId, name, userEmail);
        return new User(userId, name, userEmail, role);
    }

    private void updatePassword(int userId, String hash) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE users SET password=? WHERE user_id=?")) {
            ps.setString(1, hash);
            ps.setInt(2, userId);
            ps.executeUpdate();
        }
    }

    public List<User> findAll() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id,name,email,role FROM users ORDER BY user_id";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) users.add(new User(rs.getInt("user_id"), rs.getString("name"),
                    rs.getString("email"), rs.getString("role")));
        }
        return users;
    }

    public void addUser(String name, String email, String password, String role) throws SQLException {
        String sql = "INSERT INTO users(name,email,password,role) VALUES(?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, name.trim());
            ps.setString(2, email.trim().toLowerCase());
            ps.setString(3, PasswordUtil.hash(password));
            ps.setString(4, role);
            ps.executeUpdate();
        }
    }

    public void deleteUser(int userId) throws SQLException {
        String deleteEntries = "DELETE te FROM time_entries te JOIN goals g ON te.goal_id=g.goal_id WHERE g.user_id=?";
        String deleteGoals = "DELETE FROM goals WHERE user_id=?";
        String deleteUser = "DELETE FROM users WHERE user_id=?";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement(deleteEntries)) { ps.setInt(1, userId); ps.executeUpdate(); }
                try (PreparedStatement ps = c.prepareStatement(deleteGoals)) { ps.setInt(1, userId); ps.executeUpdate(); }
                try (PreparedStatement ps = c.prepareStatement(deleteUser)) { ps.setInt(1, userId); ps.executeUpdate(); }
                c.commit();
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public int countUsers() throws SQLException { return count("SELECT COUNT(*) FROM users"); }
    private int count(String sql) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection(); Statement s = c.createStatement(); ResultSet rs = s.executeQuery(sql)) {
            rs.next(); return rs.getInt(1);
        }
    }
}
