package org.example.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;

/**
 * Data Transfer Object for Member entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Member Data Transfer Object")
public class MemberDTO {

    @JsonProperty("id")
    @Schema(example = "1")
    private Integer id;

    @JsonProperty("fullName")
    @Schema(example = "John Doe")
    @NotBlank(message = "Full name is required")
    private String fullName;

    @JsonProperty("email")
    @Schema(example = "john@example.com")
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @JsonProperty("phone")
    @Schema(example = "+1234567890")
    @NotBlank(message = "Phone is required")
    private String phone;

    @JsonProperty("registrationDate")
    @Schema(example = "2026-01-15")
    private LocalDate registrationDate;
}
