package org.example.model.service;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.model.entity.User;
import org.example.model.enums.Role;

import java.util.List;
import java.util.Optional;

@Tag(name = "Users", description = "Authentication and user account management")
public interface UserService {

    @Operation(summary = "Authenticate a user", description = "Verifies credentials using BCrypt. Returns the User if successful.")
    Optional<User> login(
            @Parameter(description = "Username") String username,
            @Parameter(description = "Plain-text password") String plainPassword);

    @Operation(summary = "Register a new user", description = "Hashes the password and saves the account. Username must be unique and password at least 6 characters.")
    void register(
            @Parameter(description = "Username") String username,
            @Parameter(description = "Plain-text password (min 6 chars)") String plainPassword,
            @Parameter(description = "Role to assign") Role role);

    @Operation(summary = "Update an existing user account")
    void updateUser(@Parameter(description = "User with updated fields") User user);

    @Operation(summary = "Delete a user account by ID")
    void deleteUser(@Parameter(description = "User ID") int id);

    @Operation(summary = "List all user accounts")
    List<User> getAllUsers();

    @Operation(summary = "Change a user's password", description = "Hashes the new password and updates the stored hash.")
    void changePassword(
            @Parameter(description = "User ID") int userId,
            @Parameter(description = "New plain-text password (min 6 chars)") String newPlainPassword);
}
