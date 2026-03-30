package org.example.controller;

import org.example.model.entity.User;
import org.example.model.service.UserService;
import org.example.model.util.SessionContext;

import java.util.Optional;

public class LoginController {

    private final UserService userService;

    public LoginController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Attempts to authenticate the user.
     * @return true if login succeeded, false otherwise
     */
    public boolean login(String username, String password) {
        Optional<User> result = userService.login(username, password);
        result.ifPresent(SessionContext.getInstance()::setCurrentUser);
        return result.isPresent();
    }

    public void logout() {
        SessionContext.getInstance().logout();
    }
}
