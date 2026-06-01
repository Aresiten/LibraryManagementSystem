package org.example.view;

import org.example.controller.LoginController;
import org.example.model.util.SessionContext;

import javax.swing.*;
import java.awt.*;

public class LoginView extends JFrame {

    private final LoginController loginController;

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton visitAsGuestButton;
    private JLabel statusLabel;

    public LoginView(LoginController loginController) {
        this.loginController = loginController;
        initUI();
    }

    private void initUI() {
        setTitle("Library Management System – Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 280);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel titleLabel = new JLabel("Library Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        usernameField = new JTextField(18);
        panel.add(usernameField, gbc);

        gbc.gridy = 2; gbc.gridx = 0;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        passwordField = new JPasswordField(18);
        panel.add(passwordField, gbc);

        loginButton = new JButton("Login");
        visitAsGuestButton = new JButton("Browse as Visitor");
        gbc.gridy = 3; gbc.gridx = 0;
        panel.add(loginButton, gbc);
        gbc.gridx = 1;
        panel.add(visitAsGuestButton, gbc);

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setForeground(Color.RED);
        gbc.gridy = 4; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(statusLabel, gbc);

        add(panel);

        loginButton.addActionListener(e -> handleLogin());
        passwordField.addActionListener(e -> handleLogin());
        visitAsGuestButton.addActionListener(e -> openAsVisitor());
    }

    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter username and password.");
            return;
        }

        try {
            boolean success = loginController.login(username, password);
            if (success) {
                openMainView();
            } else {
                statusLabel.setText("Invalid username or password.");
                passwordField.setText("");
            }
        } catch (Exception ex) {
            statusLabel.setText("Error: " + ex.getMessage());
        }
    }

    private void openAsVisitor() {
        SessionContext.getInstance().setCurrentUser(null);
        MainView mainView = MainView.getInstance();
        mainView.refresh();
        mainView.setVisible(true);
        dispose();
    }

    private void openMainView() {
        MainView mainView = MainView.getInstance();
        mainView.refresh();
        mainView.setVisible(true);
        dispose();
    }
}
