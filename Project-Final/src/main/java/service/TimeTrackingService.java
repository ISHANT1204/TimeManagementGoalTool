package service;

import dao.TimeEntryDAO;
import model.TimeEntry;
import java.sql.SQLException;
import java.time.Duration;
import java.util.List;

public class TimeTrackingService {
    private final TimeEntryDAO dao = new TimeEntryDAO();
    public void record(TimeEntry entry) throws SQLException {
        if (entry.getGoalId()<=0 || entry.getStartTime()==null || entry.getEndTime()==null) throw new IllegalArgumentException("Select a goal and enter both date/time values.");
        long minutes = Duration.between(entry.getStartTime(),entry.getEndTime()).toMinutes();
        if (minutes<=0 || minutes>24*60) throw new IllegalArgumentException("End time must be after start time and the duration cannot exceed 24 hours.");
        entry.setDurationMinutes((int)minutes);
        dao.add(entry);
    }
    public List<TimeEntry> getEntries(int userId) throws SQLException { return dao.findByUser(userId); }
    public int getTotalMinutes(int goalId) throws SQLException { return dao.totalMinutesForGoal(goalId); }
}
