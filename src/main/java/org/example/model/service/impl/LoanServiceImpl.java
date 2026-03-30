package org.example.model.service.impl;

import org.example.model.entity.Book;
import org.example.model.entity.Loan;
import org.example.model.repository.BookRepository;
import org.example.model.repository.LoanRepository;
import org.example.model.service.LoanService;

import java.time.LocalDate;
import java.util.List;

public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public LoanServiceImpl(LoanRepository loanRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    @Override
    public void issueLoan(int bookId, int memberId, LocalDate dueDate) {
        Book book = bookRepository.findById(bookId);
        if (book == null)
            throw new IllegalArgumentException("Book not found.");
        if (book.getAvailableCopies() <= 0)
            throw new IllegalStateException("No available copies of '" + book.getTitle() + "'.");
        if (dueDate == null || dueDate.isBefore(LocalDate.now()))
            throw new IllegalArgumentException("Due date must be in the future.");

        Loan loan = new Loan();
        loan.setBookId(bookId);
        loan.setMemberId(memberId);
        loan.setLoanDate(LocalDate.now());
        loan.setDueDate(dueDate);
        loan.setStatus(Loan.Status.ACTIVE);
        loanRepository.save(loan);

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.update(book);
    }

    @Override
    public void returnBook(int loanId) {
        loanRepository.findById(loanId).ifPresent(loan -> {
            if (loan.getStatus() == Loan.Status.RETURNED)
                throw new IllegalStateException("This loan is already returned.");
            loan.setReturnDate(LocalDate.now());
            loan.setStatus(Loan.Status.RETURNED);
            loanRepository.update(loan);

            Book book = bookRepository.findById(loan.getBookId());
            if (book != null) {
                book.setAvailableCopies(book.getAvailableCopies() + 1);
                bookRepository.update(book);
            }
        });
    }

    @Override
    public void deleteLoan(int loanId) {
        loanRepository.delete(loanId);
    }

    @Override
    public List<Loan> getAllLoans() {
        return loanRepository.findAll();
    }

    @Override
    public List<Loan> getActiveLoans() {
        return loanRepository.findActive();
    }

    @Override
    public List<Loan> getOverdueLoans() {
        return loanRepository.findOverdue();
    }

    @Override
    public List<Loan> getLoansByMember(int memberId) {
        return loanRepository.findByMemberId(memberId);
    }
}
