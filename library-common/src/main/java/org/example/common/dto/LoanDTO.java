package org.example.common.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Data Transfer Object for Loan entity
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Schema(description = "Loan Data Transfer Object")
public class LoanDTO {

    @JsonProperty("id")
    @Schema(example = "1")
    private Integer id;

    @JsonProperty("bookId")
    @Schema(example = "5")
    private Integer bookId;

    @JsonProperty("bookTitle")
    @Schema(example = "The Hobbit")
    private String bookTitle;

    @JsonProperty("memberId")
    @Schema(example = "3")
    private Integer memberId;

    @JsonProperty("memberName")
    @Schema(example = "John Doe")
    private String memberName;

    @JsonProperty("loanDate")
    @Schema(example = "2026-06-01")
    private LocalDate loanDate;

    @JsonProperty("dueDate")
    @Schema(example = "2026-06-15")
    private LocalDate dueDate;

    @JsonProperty("returnDate")
    @Schema(example = "2026-06-14")
    private LocalDate returnDate;

    @JsonProperty("status")
    @Schema(example = "ACTIVE")
    private String status;
}
