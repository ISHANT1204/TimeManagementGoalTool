package gui;

import dao.GoalDAO;
import model.Goal;
import model.User;
import service.GoalService;
import util.Ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class GoalFrame extends JPanel {
    private final User user;
    private final GoalService service = new GoalService();
    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"ID","Goal","Description","Target (hours)","Deadline","Status"},0) {
        @Override public boolean isCellEditable(int row,int column) { return false; }
    };
    private final JTable table = new JTable(model);

    public GoalFrame(User user) {
        this.user=user;setLayout(new BorderLayout());
        JPanel page=Ui.page("My goals","Create goals, set target hours and keep deadlines visible.");
        Ui.styleTable(table);page.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setOpaque(false);
        JButton add=Ui.button("Add goal"),edit=Ui.button("Edit selected"),delete=Ui.button("Delete selected"),refresh=Ui.button("Refresh");
        actions.add(add);actions.add(edit);actions.add(delete);actions.add(refresh);page.add(actions,BorderLayout.SOUTH);add(page,BorderLayout.CENTER);
        add.addActionListener(e->showGoalDialog(null));edit.addActionListener(e->editSelected());delete.addActionListener(e->deleteSelected());refresh.addActionListener(e->loadGoals());
        loadGoals();
    }

    private void loadGoals() {
        model.setRowCount(0);
        try { List<Goal> goals=service.getGoals(user.getUserId()); for(Goal g:goals) model.addRow(new Object[]{g.getGoalId(),g.getTitle(),g.getDescription(),g.getTarget(),g.getDeadline(),g.getStatus()}); }
        catch(Exception ex){Ui.showError(this,ex);}
    }

    private Goal selectedGoal() {
        int view=table.getSelectedRow();if(view<0)return null;int row=table.convertRowIndexToModel(view);
        return new Goal((int)model.getValueAt(row,0),user.getUserId(),String.valueOf(model.getValueAt(row,1)),
                String.valueOf(model.getValueAt(row,2)),Double.parseDouble(String.valueOf(model.getValueAt(row,3))),
                String.valueOf(model.getValueAt(row,4)),String.valueOf(model.getValueAt(row,5)));
    }

    private void editSelected() {
        Goal goal=selectedGoal();if(goal==null){JOptionPane.showMessageDialog(this,"Select a goal first.");return;}showGoalDialog(goal);
    }

    private void showGoalDialog(Goal existing) {
        JTextField title=new JTextField(existing==null?"":existing.getTitle());
        JTextField description=new JTextField(existing==null?"":existing.getDescription());
        JTextField target=new JTextField(existing==null?"":String.valueOf(existing.getTarget()));
        JTextField deadline=new JTextField(existing==null?LocalDate.now().plusDays(7).toString():existing.getDeadline());
        JComboBox<String> status=new JComboBox<>(new String[]{"ACTIVE","COMPLETED"});if(existing!=null)status.setSelectedItem(existing.getStatus());
        JPanel form=new JPanel(new GridLayout(5,2,9,9));form.add(new JLabel("Goal title *"));form.add(title);form.add(new JLabel("Description"));form.add(description);
        form.add(new JLabel("Target hours *"));form.add(target);form.add(new JLabel("Deadline (YYYY-MM-DD) *"));form.add(deadline);form.add(new JLabel("Status"));form.add(status);
        int choice=JOptionPane.showConfirmDialog(this,form,existing==null?"Create goal":"Update goal",JOptionPane.OK_CANCEL_OPTION,JOptionPane.PLAIN_MESSAGE);
        if(choice!=JOptionPane.OK_OPTION)return;
        try {
            Goal goal=new Goal(existing==null?0:existing.getGoalId(),user.getUserId(),title.getText().trim(),description.getText().trim(),
                    Double.parseDouble(target.getText().trim()),deadline.getText().trim(),String.valueOf(status.getSelectedItem()));
            service.save(goal);loadGoals();
        } catch(Exception ex){Ui.showError(this,ex);}
    }

    private void deleteSelected() {
        Goal goal=selectedGoal();if(goal==null){JOptionPane.showMessageDialog(this,"Select a goal first.");return;}
        int choice=JOptionPane.showConfirmDialog(this,"Delete '"+goal.getTitle()+"' and its time records?","Confirm deletion",JOptionPane.YES_NO_OPTION);
        if(choice!=JOptionPane.YES_OPTION)return;
        try{service.delete(goal.getGoalId(),user.getUserId());loadGoals();}catch(Exception ex){Ui.showError(this,ex);}
    }
}
