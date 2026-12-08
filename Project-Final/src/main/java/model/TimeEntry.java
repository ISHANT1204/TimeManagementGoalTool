package model;

import java.time.LocalDateTime;

public class TimeEntry {
    private int entryId;
    private int goalId;
    private String goalTitle;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private int durationMinutes;

    public TimeEntry() { }
    public TimeEntry(int entryId, int goalId, String goalTitle,
                     LocalDateTime startTime, LocalDateTime endTime, int durationMinutes) {
        this.entryId = entryId;
        this.goalId = goalId;
        this.goalTitle = goalTitle;
        this.startTime = startTime;
        this.endTime = endTime;
        this.durationMinutes = durationMinutes;
    }
    public int getEntryId() { return entryId; }
    public void setEntryId(int entryId) { this.entryId = entryId; }
    public int getGoalId() { return goalId; }
    public void setGoalId(int goalId) { this.goalId = goalId; }
    public String getGoalTitle() { return goalTitle; }
    public void setGoalTitle(String goalTitle) { this.goalTitle = goalTitle; }
    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }
    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }
    public int getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(int durationMinutes) { this.durationMinutes = durationMinutes; }
}
