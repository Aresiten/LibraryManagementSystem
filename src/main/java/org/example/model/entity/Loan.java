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
@Schema(description = "Represents a book loan issued to a library member")
public class Loan {

    public enum Status { ACTIVE, RETURNED, OVERDUE }

    @Schema(description = "Unique identifier", example = "1")
    private int id;

    @Schema(description = "ID of the borrowed book", example = "3")
    private int bookId;

    @Schema(description = "ID of the member who borrowed the book", example = "5")
    private int memberId;

    @Schema(description = "Date the loan was issued", example = "2026-03-30")
    private LocalDate loanDate;

    @Schema(description = "Date the book is due to be returned", example = "2026-04-13")
    private LocalDate dueDate;

    @Schema(description = "Date the book was actually returned (null if still on loan)", example = "2026-04-10")
    private LocalDate returnDate;

    @Schema(description = "Current status of the loan", example = "ACTIVE")
    private Status status;

    // Convenience fields populated via JOIN queries — not stored in the loans table
    @Schema(description = "Title of the borrowed book (read-only, from JOIN)", example = "The Hobbit")
    private String bookTitle;

    @Schema(description = "Full name of the borrowing member (read-only, from JOIN)", example = "Andrei Popescu")
    private String memberName;
}
