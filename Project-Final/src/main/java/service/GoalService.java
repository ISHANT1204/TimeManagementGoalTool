package service;

import dao.GoalDAO;
import model.Goal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class GoalService {
    private final GoalDAO dao = new GoalDAO();
    public List<Goal> getGoals(int userId) throws SQLException { return dao.findByUser(userId); }
    public void save(Goal goal) throws SQLException {
        if (goal.getTitle()==null || goal.getTitle().isBlank()) throw new IllegalArgumentException("Goal title is required.");
        if (goal.getTarget()<=0) throw new IllegalArgumentException("Target hours must be greater than zero.");
        try { LocalDate.parse(goal.getDeadline()); } catch (Exception ex) { throw new IllegalArgumentException("Deadline must use YYYY-MM-DD format."); }
        if (goal.getGoalId()==0) dao.add(goal); else dao.update(goal);
    }
    public void delete(int goalId,int userId) throws SQLException { dao.delete(goalId,userId); }
}
