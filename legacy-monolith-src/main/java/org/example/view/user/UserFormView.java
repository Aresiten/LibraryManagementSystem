package org.example.view.user;

import org.example.controller.UserController;
import org.example.model.entity.User;
import org.example.model.enums.Role;

import javax.swing.*;
import java.awt.*;

public class UserFormView extends JDialog {

    private final UserController userController;
    private final User existingUser;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JComboBox<Role> roleCombo;

    public UserFormView(Window owner, User user, UserController userController) {
        super(owner, user == null ? "Add User" : "Edit User", ModalityType.APPLICATION_MODAL);
        this.userController = userController;
        this.existingUser = user;
        initUI();
        if (user != null) populateFields(user);
    }

    private void initUI() {
        setSize(360, 240);
        setLocationRelativeTo(getOwner());
        setResizable(false);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        form.add(new JLabel("Username *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        usernameField = new JTextField(16);
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.35;
        form.add(new JLabel(existingUser == null ? "Password *:" : "New Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        passwordField = new JPasswordField(16);
        form.add(passwordField, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.35;
        form.add(new JLabel("Role *:"), gbc);
        gbc.gridx = 1;
        roleCombo = new JComboBox<>(Role.values());
        form.add(roleCombo, gbc);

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

    private void populateFields(User u) {
        usernameField.setText(u.getUsername());
        roleCombo.setSelectedItem(u.getRole());
    }

    private void handleSave() {
        try {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());
            Role role = (Role) roleCombo.getSelectedItem();

            if (existingUser == null) {
                userController.createUser(username, password, role);
            } else {
                existingUser.setUsername(username);
                existingUser.setRole(role);
                userController.updateUser(existingUser);
                if (!password.isEmpty()) {
                    userController.changePassword(existingUser.getId(), password);
                }
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
