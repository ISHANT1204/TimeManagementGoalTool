package gui;

import dao.GoalDAO;
import dao.TimeEntryDAO;
import dao.UserDAO;
import util.Ui;

import javax.swing.*;
import java.awt.*;

public class SystemUsageFrame extends JPanel {
    private final JLabel users=new JLabel("Users: —"),goals=new JLabel("Goals: —"),entries=new JLabel("Time entries: —");
    public SystemUsageFrame(){
        setLayout(new BorderLayout());
        JPanel page=Ui.page("System usage","Basic totals read from the application database.");
        JPanel counts=new JPanel(new GridLayout(3,1,10,10));counts.setOpaque(false);
        for(JLabel l:new JLabel[]{users,goals,entries}){l.setFont(new Font("Segoe UI",Font.BOLD,20));l.setForeground(Ui.NAVY);l.setOpaque(true);l.setBackground(Color.WHITE);l.setBorder(BorderFactory.createEmptyBorder(17,20,17,20));counts.add(l);}
        page.add(counts,BorderLayout.CENTER);JButton refresh=Ui.button("Refresh totals");JPanel bottom=new JPanel(new FlowLayout(FlowLayout.RIGHT));bottom.setOpaque(false);bottom.add(refresh);page.add(bottom,BorderLayout.SOUTH);add(page,BorderLayout.CENTER);
        refresh.addActionListener(e->load());load();
    }
    private void load(){try{users.setText("Users: "+new UserDAO().countUsers());goals.setText("Goals: "+new GoalDAO().countGoals());entries.setText("Time entries: "+new TimeEntryDAO().countEntries());}catch(Exception ex){Ui.showError(this,ex);}}
}
