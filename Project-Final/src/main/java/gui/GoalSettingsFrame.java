package gui;

import dao.GoalSettingsDAO;
import model.GoalSetting;
import util.Ui;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class GoalSettingsFrame extends JPanel {
    private final GoalSettingsDAO dao=new GoalSettingsDAO();
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Goal type","Tracking metric"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    public GoalSettingsFrame(){
        setLayout(new BorderLayout());
        JPanel page=Ui.page("Goal settings","Maintain goal categories and the metric used to track them.");Ui.styleTable(table);page.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setOpaque(false);JButton add=Ui.button("Add setting"),remove=Ui.button("Delete setting"),refresh=Ui.button("Refresh");actions.add(add);actions.add(remove);actions.add(refresh);page.add(actions,BorderLayout.SOUTH);add(page,BorderLayout.CENTER);
        add.addActionListener(e->addSetting());remove.addActionListener(e->deleteSetting());refresh.addActionListener(e->load());load();
    }
    private void load(){model.setRowCount(0);try{for(GoalSetting s:dao.findAll())model.addRow(new Object[]{s.getSettingId(),s.getGoalType(),s.getTrackingMetric()});}catch(Exception ex){Ui.showError(this,ex);}}
    private void addSetting(){
        JTextField type=new JTextField(),metric=new JTextField("Hours");JPanel p=new JPanel(new GridLayout(2,2,8,8));p.add(new JLabel("Goal type"));p.add(type);p.add(new JLabel("Tracking metric"));p.add(metric);
        if(JOptionPane.showConfirmDialog(this,p,"Add goal setting",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        if(type.getText().isBlank()||metric.getText().isBlank()){JOptionPane.showMessageDialog(this,"Both fields are required.");return;}
        try{dao.add(type.getText(),metric.getText());load();}catch(Exception ex){Ui.showError(this,ex);}
    }
    private void deleteSetting(){int view=table.getSelectedRow();if(view<0){JOptionPane.showMessageDialog(this,"Select a setting first.");return;}int row=table.convertRowIndexToModel(view);int id=(int)model.getValueAt(row,0);try{dao.delete(id);load();}catch(Exception ex){Ui.showError(this,ex);}}
}
