package gui;

import dao.UserDAO;
import model.User;
import util.Ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ManageUsersFrame extends JPanel {
    private final User admin;
    private final UserDAO dao=new UserDAO();
    private final DefaultTableModel model=new DefaultTableModel(new Object[]{"ID","Name","Email","Role"},0){@Override public boolean isCellEditable(int r,int c){return false;}};
    private final JTable table=new JTable(model);
    public ManageUsersFrame(User admin){
        this.admin=admin;setLayout(new BorderLayout());
        JPanel page=Ui.page("User management","Create accounts and remove users who no longer need access.");Ui.styleTable(table);page.add(new JScrollPane(table),BorderLayout.CENTER);
        JPanel actions=new JPanel(new FlowLayout(FlowLayout.RIGHT));actions.setOpaque(false);JButton add=Ui.button("Add user"),delete=Ui.button("Delete selected"),refresh=Ui.button("Refresh");actions.add(add);actions.add(delete);actions.add(refresh);page.add(actions,BorderLayout.SOUTH);add(page,BorderLayout.CENTER);
        add.addActionListener(e->addUser());delete.addActionListener(e->deleteUser());refresh.addActionListener(e->loadUsers());loadUsers();
    }
    private void loadUsers(){model.setRowCount(0);try{List<User> users=dao.findAll();for(User u:users)model.addRow(new Object[]{u.getUserId(),u.getName(),u.getEmail(),u.getRole()});}catch(Exception ex){Ui.showError(this,ex);}}
    private void addUser(){
        JTextField name=new JTextField(),email=new JTextField();JPasswordField password=new JPasswordField();JComboBox<String> role=new JComboBox<>(new String[]{"USER","ADMIN"});
        JPanel p=new JPanel(new GridLayout(4,2,8,8));p.add(new JLabel("Name"));p.add(name);p.add(new JLabel("Email"));p.add(email);p.add(new JLabel("Password (min 6 chars)"));p.add(password);p.add(new JLabel("Role"));p.add(role);
        if(JOptionPane.showConfirmDialog(this,p,"Add user",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        String pwd=new String(password.getPassword());if(name.getText().isBlank()||email.getText().isBlank()||pwd.length()<6){JOptionPane.showMessageDialog(this,"Enter a name, email and password with at least 6 characters.");return;}
        try{dao.addUser(name.getText(),email.getText(),pwd,String.valueOf(role.getSelectedItem()));loadUsers();}catch(Exception ex){Ui.showError(this,ex);}
    }
    private void deleteUser(){
        int view=table.getSelectedRow();if(view<0){JOptionPane.showMessageDialog(this,"Select a user first.");return;}int row=table.convertRowIndexToModel(view);int id=(int)model.getValueAt(row,0);
        if(id==admin.getUserId()){JOptionPane.showMessageDialog(this,"You cannot delete the account currently in use.");return;}
        if(JOptionPane.showConfirmDialog(this,"Delete this user and their goals/time records?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try{dao.deleteUser(id);loadUsers();}catch(Exception ex){Ui.showError(this,ex);}
    }
}
