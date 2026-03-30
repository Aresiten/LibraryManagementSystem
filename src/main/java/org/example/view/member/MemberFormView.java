package org.example.view.member;

import org.example.controller.MemberController;
import org.example.model.entity.Member;

import javax.swing.*;
import java.awt.*;

public class MemberFormView extends JDialog {

    private final MemberController memberController;
    private final Member existingMember;

    private JTextField nameField, emailField, phoneField;

    public MemberFormView(Window owner, Member member, MemberController memberController) {
        super(owner, member == null ? "Add Member" : "Edit Member", ModalityType.APPLICATION_MODAL);
        this.memberController = memberController;
        this.existingMember = member;
        initUI();
        if (member != null) populateFields(member);
    }

    private void initUI() {
        setSize(380, 250);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField  = addRow(form, gbc, 0, "Full Name *:");
        emailField = addRow(form, gbc, 1, "Email *:");
        phoneField = addRow(form, gbc, 2, "Phone:");

        JButton saveBtn   = new JButton("Save");
        JButton cancelBtn = new JButton("Cancel");
        saveBtn.addActionListener(e -> handleSave());
        cancelBtn.addActionListener(e -> dispose());

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(btnPanel, BorderLayout.SOUTH);
    }

    private JTextField addRow(JPanel panel, GridBagConstraints gbc, int row, String label) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        JTextField field = new JTextField(18);
        panel.add(field, gbc);
        return field;
    }

    private void populateFields(Member m) {
        nameField.setText(m.getFullName());
        emailField.setText(m.getEmail() != null ? m.getEmail() : "");
        phoneField.setText(m.getPhone() != null ? m.getPhone() : "");
    }

    private void handleSave() {
        try {
            String name  = nameField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (existingMember == null) {
                Member m = new Member(0, name, email, phone, null);
                memberController.addMember(m);
            } else {
                existingMember.setFullName(name);
                existingMember.setEmail(email);
                existingMember.setPhone(phone);
                memberController.updateMember(existingMember);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
