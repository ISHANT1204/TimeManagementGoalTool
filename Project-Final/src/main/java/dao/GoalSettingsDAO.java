package dao;

import model.GoalSetting;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GoalSettingsDAO {
    public List<GoalSetting> findAll() throws SQLException {
        List<GoalSetting> list = new ArrayList<>();
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement("SELECT * FROM goal_settings ORDER BY goal_type"); ResultSet rs=ps.executeQuery()) {
            while(rs.next()) list.add(new GoalSetting(rs.getInt("setting_id"),rs.getString("goal_type"),rs.getString("tracking_metric")));
        }
        return list;
    }
    public void add(String type, String metric) throws SQLException {
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement("INSERT INTO goal_settings(goal_type,tracking_metric) VALUES(?,?)")) {
            ps.setString(1,type.trim()); ps.setString(2,metric.trim()); ps.executeUpdate();
        }
    }
    public void delete(int id) throws SQLException {
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement("DELETE FROM goal_settings WHERE setting_id=?")) { ps.setInt(1,id); ps.executeUpdate(); }
    }
}
