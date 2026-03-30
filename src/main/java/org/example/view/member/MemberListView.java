package org.example.view.member;

import org.example.controller.MemberController;
import org.example.model.entity.Member;
import org.example.model.enums.Role;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MemberListView extends JPanel {

    private final MemberController memberController;
    private final Role role;

    private JTextField searchField;
    private JTable table;
    private DefaultTableModel tableModel;

    private static final String[] COLUMNS = {"ID", "Full Name", "Email", "Phone", "Registered"};

    public MemberListView(MemberController memberController, Role role) {
        this.memberController = memberController;
        this.role = role;
        initUI();
        loadMembers();
    }

    private void initUI() {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        topPanel.add(new JLabel("Search by name:"));
        searchField = new JTextField(18);
        topPanel.add(searchField);
        JButton searchBtn = new JButton("Search");
        searchBtn.addActionListener(e -> loadMembers());
        topPanel.add(searchBtn);
        JButton clearBtn = new JButton("Clear");
        clearBtn.addActionListener(e -> { searchField.setText(""); loadMembers(); });
        topPanel.add(clearBtn);
        add(topPanel, BorderLayout.NORTH);

        tableModel = new DefaultTableModel(COLUMNS, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getColumnModel().getColumn(0).setMaxWidth(50);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 4));

        JButton addBtn = new JButton("Add Member");
        addBtn.addActionListener(e -> openAddForm());
        btnPanel.add(addBtn);

        JButton editBtn = new JButton("Edit Member");
        editBtn.addActionListener(e -> openEditForm());
        btnPanel.add(editBtn);

        if (role == Role.ADMINISTRATOR) {
            JButton deleteBtn = new JButton("Delete Member");
            deleteBtn.addActionListener(e -> deleteSelected());
            btnPanel.add(deleteBtn);
        }

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadMembers());
        btnPanel.add(refreshBtn);

        add(btnPanel, BorderLayout.SOUTH);
    }

    private void loadMembers() {
        try {
            List<Member> members = memberController.getMembers(searchField.getText().trim());
            tableModel.setRowCount(0);
            for (Member m : members) {
                tableModel.addRow(new Object[]{
                        m.getId(), m.getFullName(), m.getEmail(), m.getPhone(),
                        m.getRegistrationDate() != null ? m.getRegistrationDate().toString() : ""
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openAddForm() {
        MemberFormView form = new MemberFormView(SwingUtilities.getWindowAncestor(this), null, memberController);
        form.setVisible(true);
        loadMembers();
    }

    private void openEditForm() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a member first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        Member member = memberController.getMember(id);
        if (member == null) { JOptionPane.showMessageDialog(this, "Member not found."); return; }
        MemberFormView form = new MemberFormView(SwingUtilities.getWindowAncestor(this), member, memberController);
        form.setVisible(true);
        loadMembers();
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Select a member first."); return; }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete member '" + name + "'?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                memberController.deleteMember(id);
                loadMembers();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
