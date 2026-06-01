package org.example.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object for User entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "User Data Transfer Object")
public class UserDTO {

    @JsonProperty("id")
    @Schema(example = "1")
    private Integer id;

    @JsonProperty("username")
    @Schema(example = "john_doe")
    private String username;

    @JsonProperty("role")
    @Schema(example = "LIBRARIAN")
    private String role;
}
