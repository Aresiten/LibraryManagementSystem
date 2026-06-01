package org.example.model.entity;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Represents a registered library member")
public class Member {

    @Schema(description = "Unique identifier", example = "1")
    private int id;

    @Schema(description = "Full name of the member", example = "Andrei Popescu")
    private String fullName;

    @Schema(description = "Email address", example = "andrei.popescu91@example.com")
    private String email;

    @Schema(description = "Phone number", example = "+40 721 345 678")
    private String phone;

    @Schema(description = "Date the member was registered", example = "2026-03-30")
    private LocalDate registrationDate;
}
