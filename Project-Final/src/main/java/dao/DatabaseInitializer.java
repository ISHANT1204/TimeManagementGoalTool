package dao;

import util.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

/** Creates missing tables and ensures stable demo accounts and goal settings exist. */
public final class DatabaseInitializer {
    private DatabaseInitializer() { }

    public static void initialize() throws Exception {
        try (Connection connection = DatabaseConnection.getConnection();
             Statement statement = connection.createStatement()) {
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "user_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "name VARCHAR(100) NOT NULL," +
                    "email VARCHAR(150) NOT NULL UNIQUE," +
                    "password VARCHAR(100) NOT NULL," +
                    "role VARCHAR(20) NOT NULL)");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS goals (" +
                    "goal_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "user_id INT NOT NULL," +
                    "title VARCHAR(100) NOT NULL," +
                    "description VARCHAR(255)," +
                    "target DECIMAL(10,2) NOT NULL," +
                    "deadline DATE NOT NULL," +
                    "status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'," +
                    "FOREIGN KEY (user_id) REFERENCES users(user_id))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS time_entries (" +
                    "entry_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "goal_id INT NOT NULL," +
                    "start_time DATETIME NOT NULL," +
                    "end_time DATETIME NOT NULL," +
                    "duration INT NOT NULL," +
                    "FOREIGN KEY (goal_id) REFERENCES goals(goal_id))");
            statement.executeUpdate("CREATE TABLE IF NOT EXISTS goal_settings (" +
                    "setting_id INT PRIMARY KEY AUTO_INCREMENT," +
                    "goal_type VARCHAR(50) NOT NULL," +
                    "tracking_metric VARCHAR(50) NOT NULL)");
        }
        seedUsers();
        seedSettings();
    }

    private static void seedUsers() throws Exception {
        ensureSeedUser("Project Administrator", "admin@gmail.com", "admin123", "ADMIN");

        // Migrate the earlier classroom demo account to a neutral demo user.
        if (userExists("user@gmail.com")) {
            return;
        }
        if (userExists("rahul@gmail.com")) {
            try (Connection c = DatabaseConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "UPDATE users SET name=?, email=?, password=?, role=? WHERE email=?")) {
                ps.setString(1, "User");
                ps.setString(2, "user@gmail.com");
                ps.setString(3, PasswordUtil.hash("user123"));
                ps.setString(4, "USER");
                ps.setString(5, "rahul@gmail.com");
                ps.executeUpdate();
            }
        } else {
            ensureSeedUser("User", "user@gmail.com", "user123", "USER");
        }
    }

    private static boolean userExists(String email) throws Exception {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT 1 FROM users WHERE email=?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    private static void ensureSeedUser(String name, String email, String password, String role) throws Exception {
        if (userExists(email)) {
            return;
        }
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO users(name,email,password,role) VALUES(?,?,?,?)")) {
            addSeedUser(ps, name, email, password, role);
        }
    }

    private static void addSeedUser(PreparedStatement ps, String name, String email,
                                   String password, String role) throws Exception {
        ps.setString(1, name);
        ps.setString(2, email);
        ps.setString(3, PasswordUtil.hash(password));
        ps.setString(4, role);
        ps.executeUpdate();
    }

    private static void seedSettings() throws Exception {
        int settingCount;
        try (Connection c = DatabaseConnection.getConnection();
             Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("SELECT COUNT(*) FROM goal_settings")) {
            rs.next();
            settingCount = rs.getInt(1);
        }
        if (settingCount == 0) {
            try (Connection c = DatabaseConnection.getConnection();
                 PreparedStatement ps = c.prepareStatement(
                         "INSERT INTO goal_settings(goal_type,tracking_metric) VALUES(?,?)")) {
                for (String type : new String[]{"Study", "Exercise", "Reading", "Personal"}) {
                    ps.setString(1, type);
                    ps.setString(2, "Hours");
                    ps.executeUpdate();
                }
            }
        }
    }
}
