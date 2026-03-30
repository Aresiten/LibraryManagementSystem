package org.example.model.service.impl;

import org.example.model.entity.User;
import org.example.model.enums.Role;
import org.example.model.repository.UserRepository;
import org.example.model.service.UserService;
import org.example.model.util.PasswordUtil;

import java.util.List;
import java.util.Optional;

public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public Optional<User> login(String username, String plainPassword) {
        return userRepository.findByUsername(username)
                .filter(u -> PasswordUtil.verifyPassword(plainPassword, u.getPasswordHash()));
    }

    @Override
    public void register(String username, String plainPassword, Role role) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username cannot be empty.");
        if (plainPassword == null || plainPassword.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (userRepository.findByUsername(username).isPresent())
            throw new IllegalArgumentException("Username '" + username + "' is already taken.");
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(PasswordUtil.hashPassword(plainPassword));
        user.setRole(role);
        userRepository.save(user);
    }

    @Override
    public void updateUser(User user) {
        userRepository.update(user);
    }

    @Override
    public void deleteUser(int id) {
        userRepository.delete(id);
    }

    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public void changePassword(int userId, String newPlainPassword) {
        if (newPlainPassword == null || newPlainPassword.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        userRepository.findById(userId).ifPresent(u -> {
            u.setPasswordHash(PasswordUtil.hashPassword(newPlainPassword));
            userRepository.update(u);
        });
    }
}
