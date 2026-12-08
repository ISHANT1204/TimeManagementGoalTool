package dao;

import model.TimeEntry;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TimeEntryDAO {
    public void add(TimeEntry entry) throws SQLException {
        String sql = "INSERT INTO time_entries(goal_id,start_time,end_time,duration) VALUES(?,?,?,?)";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1, entry.getGoalId());
            ps.setTimestamp(2, Timestamp.valueOf(entry.getStartTime()));
            ps.setTimestamp(3, Timestamp.valueOf(entry.getEndTime()));
            ps.setInt(4, entry.getDurationMinutes());
            ps.executeUpdate();
        }
    }

    public List<TimeEntry> findByGoal(int goalId) throws SQLException {
        List<TimeEntry> entries = new ArrayList<>();
        String sql = "SELECT te.*,g.title FROM time_entries te JOIN goals g ON te.goal_id=g.goal_id WHERE te.goal_id=? ORDER BY te.start_time DESC";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1, goalId);
            try (ResultSet rs=ps.executeQuery()) { while(rs.next()) entries.add(map(rs)); }
        }
        return entries;
    }

    public List<TimeEntry> findByUser(int userId) throws SQLException {
        List<TimeEntry> entries = new ArrayList<>();
        String sql = "SELECT te.*,g.title FROM time_entries te JOIN goals g ON te.goal_id=g.goal_id WHERE g.user_id=? ORDER BY te.start_time DESC";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs=ps.executeQuery()) { while(rs.next()) entries.add(map(rs)); }
        }
        return entries;
    }

    private TimeEntry map(ResultSet rs) throws SQLException {
        return new TimeEntry(rs.getInt("entry_id"), rs.getInt("goal_id"), rs.getString("title"),
                rs.getTimestamp("start_time").toLocalDateTime(), rs.getTimestamp("end_time").toLocalDateTime(), rs.getInt("duration"));
    }

    public int totalMinutesForGoal(int goalId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(duration),0) FROM time_entries WHERE goal_id=?";
        try (Connection c=DatabaseConnection.getConnection(); PreparedStatement ps=c.prepareStatement(sql)) {
            ps.setInt(1, goalId); try (ResultSet rs=ps.executeQuery()) { rs.next(); return rs.getInt(1); }
        }
    }

    public int countEntries() throws SQLException {
        try (Connection c=DatabaseConnection.getConnection(); Statement s=c.createStatement(); ResultSet rs=s.executeQuery("SELECT COUNT(*) FROM time_entries")) { rs.next(); return rs.getInt(1); }
    }
}
