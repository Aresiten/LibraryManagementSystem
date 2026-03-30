package org.example.view.user;

import org.example.controller.UserController;
import org.example.model.entity.User;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserListView extends JPanel {

    private final UserController userController;
    private JTable table;
    private DefaultTableModel tableModel;

    private static final String[] COLUMNS = {"ID", "Username", "Role"};

    public UserListView(UserController userController) {
        this.userController = userController;
        initUI();
        loadUsers();
    }

    private void initUI() {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));

        JButton addBtn = new JButton("Add User");
        addBtn.addActionListener(e -> openAddForm());
        btnPanel.add(addBtn);

        JButton editBtn = new JButton("Edit User");
        editBtn.addActionListener(e -> openEditForm());
        btnPanel.add(editBtn);

        JButton deleteBtn = new JButton("Delete User");
        deleteBtn.addActionListener(e -> deleteSelected());
        btnPanel.add(deleteBtn);

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadUsers());
        btnPanel.add(refreshBtn);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadUsers() {
        try {
            List<User> users = userController.getAllUsers();
            tableModel.setRowCount(0);
            for (User u : users) {
                tableModel.addRow(new Object[]{u.getId(), u.getUsername(), u.getRole()});
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAddForm() {
        UserFormView form = new UserFormView(SwingUtilities.getWindowAncestor(this), null, userController);
        form.setVisible(true);
        loadUsers();
    }

    private void openEditForm() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        String username = (String) tableModel.getValueAt(row, 1);
        String roleStr  = tableModel.getValueAt(row, 2).toString();
        User stub = new User();
        stub.setId(id);
        stub.setUsername(username);
        stub.setRole(org.example.model.enums.Role.valueOf(roleStr));
        UserFormView form = new UserFormView(SwingUtilities.getWindowAncestor(this), stub, userController);
        form.setVisible(true);
        loadUsers();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a user first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        String username = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete user '" + username + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                userController.deleteUser(id);
                loadUsers();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
