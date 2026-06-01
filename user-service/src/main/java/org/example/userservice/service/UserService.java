package org.example.userservice.service;

import lombok.RequiredArgsConstructor;
import org.example.common.dto.UserDTO;
import org.example.userservice.entity.Role;
import org.example.userservice.entity.User;
import org.example.userservice.repository.UserRepository;
import org.example.userservice.util.PasswordUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepository;

    public UserDTO register(String username, String plainPassword, Role role) {
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username cannot be empty.");
        if (plainPassword == null || plainPassword.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters.");
        if (userRepository.existsByUsername(username)) throw new IllegalArgumentException("Username is already taken.");

        User saved = userRepository.save(User.builder()
                .username(username)
                .passwordHash(PasswordUtil.hashPassword(plainPassword))
                .role(role != null ? role : Role.VISITOR)
                .build());
        return toDTO(saved);
    }

    @Transactional(readOnly = true)
    public UserDTO login(String username, String plainPassword) {
        User user = userRepository.findByUsername(username)
                .filter(u -> PasswordUtil.verifyPassword(plainPassword, u.getPasswordHash()))
                .orElseThrow(() -> new RuntimeException("Invalid username or password"));
        return toDTO(user);
    }

    @Transactional(readOnly = true)
    public List<UserDTO> getAllUsers() {
        return userRepository.findAll().stream().map(this::toDTO).collect(Collectors.toList());
    }

    public void deleteUser(Integer id) {
        userRepository.deleteById(id);
    }

    public void changePassword(Integer id, String newPassword) {
        if (newPassword == null || newPassword.length() < 6) throw new IllegalArgumentException("Password must be at least 6 characters.");
        User user = userRepository.findById(id).orElseThrow(() -> new RuntimeException("User not found with ID: " + id));
        user.setPasswordHash(PasswordUtil.hashPassword(newPassword));
        userRepository.save(user);
    }

    private UserDTO toDTO(User user) {
        return UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .role(user.getRole().name())
                .build();
    }
}
