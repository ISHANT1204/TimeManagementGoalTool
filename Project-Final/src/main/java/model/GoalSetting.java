package model;

public class GoalSetting {
    private int settingId;
    private String goalType;
    private String trackingMetric;

    public GoalSetting(int settingId, String goalType, String trackingMetric) {
        this.settingId = settingId;
        this.goalType = goalType;
        this.trackingMetric = trackingMetric;
    }
    public int getSettingId() { return settingId; }
    public String getGoalType() { return goalType; }
    public String getTrackingMetric() { return trackingMetric; }
}
