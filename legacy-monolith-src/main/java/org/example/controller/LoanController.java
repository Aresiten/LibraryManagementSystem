package org.example.controller;

import org.example.model.entity.Loan;
import org.example.model.enums.Role;
import org.example.model.service.ExportService;
import org.example.model.service.LoanService;
import org.example.model.service.export.*;
import org.example.model.util.SessionContext;

import java.time.LocalDate;
import java.util.List;

/**
 * Controller for loan management operations.
 * Enforces role-based access control as per Assignment 2 requirements.
 *
 * Role permissions:
 * - VISITOR: No access
 * - LIBRARIAN: Can issue, return, view, and export loans
 * - ADMINISTRATOR: Full access including deletion
 *
 * Design Pattern: Strategy (for export formats)
 * - Allows selecting export format (JSON, XML, CSV) at runtime
 */
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    /**
     * Get all loans
     * Requires: LIBRARIAN or ADMINISTRATOR role
     */
    public List<Loan> getAllLoans() {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        return loanService.getAllLoans();
    }

    /**
     * Get active loans only
     * Requires: LIBRARIAN or ADMINISTRATOR role
     */
    public List<Loan> getActiveLoans() {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        return loanService.getActiveLoans();
    }

    /**
     * Get overdue loans only
     * Requires: LIBRARIAN or ADMINISTRATOR role
     */
    public List<Loan> getOverdueLoans() {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        return loanService.getOverdueLoans();
    }

    /**
     * Issue a new loan
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * Fires LoanIssuedEvent for notification listeners
     */
    public void issueLoan(int bookId, int memberId, LocalDate dueDate) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        loanService.issueLoan(bookId, memberId, dueDate);
    }

    /**
     * Return a loaned book
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * Fires LoanReturnedEvent for notification listeners
     */
    public void returnBook(int loanId) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        loanService.returnBook(loanId);
    }

    /**
     * Delete a loan record
     * Requires: ADMINISTRATOR role only
     */
    public void deleteLoan(int loanId) {
        requireRole(Role.ADMINISTRATOR);
        loanService.deleteLoan(loanId);
    }

    /**
     * Export loans to JSON format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param filterStatus optional status filter (ALL, ACTIVE, OVERDUE)
     * @return path to exported file
     */
    public String exportLoansAsJson(String filterStatus) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Loan> loans = getLoansFiltered(filterStatus);
        return ExportService.exportToFile(loans, new JsonExportStrategy<>(), "loans_export");
    }

    /**
     * Export loans to XML format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param filterStatus optional status filter (ALL, ACTIVE, OVERDUE)
     * @return path to exported file
     */
    public String exportLoansAsXml(String filterStatus) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Loan> loans = getLoansFiltered(filterStatus);
        return ExportService.exportToFile(loans, new XmlExportStrategy<>(), "loans_export");
    }

    /**
     * Export loans to CSV format
     * Requires: LIBRARIAN or ADMINISTRATOR role
     * @param filterStatus optional status filter (ALL, ACTIVE, OVERDUE)
     * @return path to exported file
     */
    public String exportLoansAsCsv(String filterStatus) {
        requireRole(Role.LIBRARIAN, Role.ADMINISTRATOR);
        List<Loan> loans = getLoansFiltered(filterStatus);
        return ExportService.exportToFile(loans, new CsvExportStrategy<>(), "loans_export");
    }

    /**
     * Get loans filtered by status
     * @param status filter: ALL, ACTIVE, OVERDUE
     * @return filtered list of loans
     */
    private List<Loan> getLoansFiltered(String status) {
        if (status == null || status.equalsIgnoreCase("ALL")) {
            return loanService.getAllLoans();
        } else if (status.equalsIgnoreCase("ACTIVE")) {
            return loanService.getActiveLoans();
        } else if (status.equalsIgnoreCase("OVERDUE")) {
            return loanService.getOverdueLoans();
        }
        return loanService.getAllLoans();
    }

    /**
     * Verify that the current user has one of the required roles
     * @param roles allowed roles for the operation
     * @throws SecurityException if user lacks required role
     */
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
