package org.example.controller;

import org.example.model.entity.Loan;
import org.example.model.enums.Role;
import org.example.model.service.LoanService;
import org.example.model.util.SessionContext;

import java.time.LocalDate;
import java.util.List;

public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    public List<Loan> getAllLoans() {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        return loanService.getAllLoans();
    }

    public List<Loan> getActiveLoans() {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        return loanService.getActiveLoans();
    }

    public List<Loan> getOverdueLoans() {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        return loanService.getOverdueLoans();
    }

    public void issueLoan(int bookId, int memberId, LocalDate dueDate) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        loanService.issueLoan(bookId, memberId, dueDate);
    }

    public void returnBook(int loanId) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        loanService.returnBook(loanId);
    }

    public void deleteLoan(int loanId) {
        requireRole(Role.ADMINISTRATOR);
        loanService.deleteLoan(loanId);
    }

    private void requireRole(Role... roles) {
        Role current = SessionContext.getInstance().getCurrentUser() != null
                ? SessionContext.getInstance().getCurrentUser().getRole()
                : null;
        for (Role r : roles) {
            if (r == current) return;
        }
        throw new SecurityException("Access denied: insufficient permissions.");
    }
}
