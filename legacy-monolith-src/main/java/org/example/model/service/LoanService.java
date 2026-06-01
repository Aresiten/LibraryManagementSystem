package org.example.model.service;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.model.entity.Loan;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Loans", description = "Operations for issuing and managing book loans")
public interface LoanService {

    @Operation(summary = "Issue a book loan",
               description = "Creates a loan record and decrements the book's available copies. Fails if no copies are available or due date is in the past.")
    void issueLoan(
            @Parameter(description = "ID of the book to lend") int bookId,
            @Parameter(description = "ID of the member borrowing the book") int memberId,
            @Parameter(description = "Due date for returning the book") LocalDate dueDate);

    @Operation(summary = "Return a book",
               description = "Marks the loan as RETURNED, records the return date, and increments the book's available copies.")
    void returnBook(@Parameter(description = "Loan ID") int loanId);

    @Operation(summary = "Delete a loan record by ID")
    void deleteLoan(@Parameter(description = "Loan ID") int loanId);

    @Operation(summary = "List all loans")
    List<Loan> getAllLoans();

    @Operation(summary = "List active loans", description = "Returns loans with status ACTIVE.")
    List<Loan> getActiveLoans();

    @Operation(summary = "List overdue loans", description = "Returns active loans whose due date is before today.")
    List<Loan> getOverdueLoans();

    @Operation(summary = "List loans by member")
    List<Loan> getLoansByMember(@Parameter(description = "Member ID") int memberId);
}
