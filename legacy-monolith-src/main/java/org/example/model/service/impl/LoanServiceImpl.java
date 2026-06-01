package org.example.model.service.impl;

import org.example.model.entity.Book;
import org.example.model.entity.Loan;
import org.example.model.event.*;
import org.example.model.repository.BookRepository;
import org.example.model.repository.LoanRepository;
import org.example.model.service.LoanService;

import java.time.LocalDate;
import java.util.List;

/**
 * Service implementation for loan management with event-driven capabilities.
 *
 * Design Pattern: Observer (Event-Driven Architecture)
 * - Fires domain events when loans are issued or returned
 * - Events are published to RabbitMQ for listeners (NotificationService, etc.)
 *
 * This refactoring supports Assignment 2 requirements:
 * - Emits LoanIssuedEvent, LoanReturnedEvent
 * - NotificationService listens to these events and sends email notifications
 */
public class LoanServiceImpl implements LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final EventPublisher eventPublisher;

    public LoanServiceImpl(LoanRepository loanRepository, BookRepository bookRepository, EventPublisher eventPublisher) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.eventPublisher = eventPublisher;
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

        // Publish event for subscribers (email notifications, etc.)
        if (eventPublisher != null) {
            loan.setBookTitle(book.getTitle()); // Populate convenience fields
            DomainEvent event = new LoanIssuedEvent(loan);
            eventPublisher.publish(event);
        }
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

                // Publish event for subscribers (email notifications, etc.)
                if (eventPublisher != null) {
                    loan.setBookTitle(book.getTitle()); // Populate convenience fields
                    DomainEvent event = new LoanReturnedEvent(loan);
                    eventPublisher.publish(event);
                }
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
