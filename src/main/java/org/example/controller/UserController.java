package org.example.controller;

import org.example.model.entity.User;
import org.example.model.enums.Role;
import org.example.model.service.UserService;
import org.example.model.util.SessionContext;

import java.util.List;

public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    public List<User> getAllUsers() {
        requireRole(Role.ADMINISTRATOR);
        return userService.getAllUsers();
    }

    public void createUser(String username, String password, Role role) {
        requireRole(Role.ADMINISTRATOR);
        userService.register(username, password, role);
    }

    public void updateUser(User user) {
        requireRole(Role.ADMINISTRATOR);
        userService.updateUser(user);
    }

    public void deleteUser(int id) {
        requireRole(Role.ADMINISTRATOR);
        userService.deleteUser(id);
    }

    public void changePassword(int userId, String newPassword) {
        requireRole(Role.ADMINISTRATOR);
        userService.changePassword(userId, newPassword);
    }

    private void requireRole(Role... roles) {
        Role current = SessionContext.getInstance().getCurrentUser() != null
                ? SessionContext.getInstance().getCurrentUser().getRole()
                : null;
        for (Role r : roles) {
            if (r == current) return;
        }
        throw new SecurityException("Access denied: insufficient permissions.");
    }
}
