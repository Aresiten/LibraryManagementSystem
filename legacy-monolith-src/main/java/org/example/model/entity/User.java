package org.example.model.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.model.enums.Role;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Represents a system user account")
public class User {

    @Schema(description = "Unique identifier", example = "1")
    private int id;

    @Schema(description = "Login username", example = "admin")
    private String username;

    @Schema(description = "BCrypt-hashed password (never returned in plain text)")
    private String passwordHash;

    @Schema(description = "User role governing system permissions", example = "ADMINISTRATOR")
    private Role role;
}
