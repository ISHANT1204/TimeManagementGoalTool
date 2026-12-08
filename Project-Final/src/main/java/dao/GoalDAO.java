package dao;

import model.Goal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GoalDAO {
    public List<Goal> findByUser(int userId) throws SQLException {
        List<Goal> goals = new ArrayList<>();
        String sql = "SELECT * FROM goals WHERE user_id=? ORDER BY deadline,goal_id";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) goals.add(map(rs));
            }
        }
        return goals;
    }

    public List<Goal> findAll() throws SQLException {
        List<Goal> goals = new ArrayList<>();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM goals ORDER BY deadline,goal_id");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) goals.add(map(rs));
        }
        return goals;
    }

    private Goal map(ResultSet rs) throws SQLException {
        return new Goal(rs.getInt("goal_id"), rs.getInt("user_id"), rs.getString("title"),
                rs.getString("description"), rs.getDouble("target"), rs.getString("deadline"), rs.getString("status"));
    }

    public void add(Goal goal) throws SQLException {
        String sql = "INSERT INTO goals(user_id,title,description,target,deadline,status) VALUES(?,?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            bind(ps, goal); ps.executeUpdate();
        }
    }

    public void update(Goal goal) throws SQLException {
        String sql = "UPDATE goals SET title=?,description=?,target=?,deadline=?,status=? WHERE goal_id=? AND user_id=?";
        try (Connection c = DatabaseConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, goal.getTitle()); ps.setString(2, goal.getDescription());
            ps.setDouble(3, goal.getTarget()); ps.setDate(4, Date.valueOf(goal.getDeadline()));
            ps.setString(5, goal.getStatus()); ps.setInt(6, goal.getGoalId()); ps.setInt(7, goal.getUserId());
            ps.executeUpdate();
        }
    }

    private void bind(PreparedStatement ps, Goal goal) throws SQLException {
        ps.setInt(1, goal.getUserId()); ps.setString(2, goal.getTitle()); ps.setString(3, goal.getDescription());
        ps.setDouble(4, goal.getTarget()); ps.setDate(5, Date.valueOf(goal.getDeadline())); ps.setString(6, goal.getStatus());
    }

    public void delete(int goalId, int userId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM time_entries WHERE goal_id=?")) {
                    ps.setInt(1, goalId); ps.executeUpdate();
                }
                try (PreparedStatement ps = c.prepareStatement("DELETE FROM goals WHERE goal_id=? AND user_id=?")) {
                    ps.setInt(1, goalId); ps.setInt(2, userId); ps.executeUpdate();
                }
                c.commit();
            } catch (SQLException ex) { c.rollback(); throw ex; }
            finally { c.setAutoCommit(true); }
        }
    }

    public int countGoals() throws SQLException {
        try (Connection c=DatabaseConnection.getConnection(); Statement s=c.createStatement(); ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM goals")) { rs.next(); return rs.getInt(1); }
    }
}
