package org.example.loanservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.dto.LoanDTO;
import org.example.common.event.LoanIssuedEvent;
import org.example.common.event.LoanReturnedEvent;
import org.example.loanservice.entity.Loan;
import org.example.loanservice.repository.LoanRepository;
import org.springframework.beans.factory.annotation.Value;
import org.example.loanservice.event.LoanEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service for managing loans
 */
@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class LoanService {

    private final LoanRepository loanRepository;
    private final LoanEventPublisher loanEventPublisher;
    private final RestTemplate restTemplate;

    @Value("${services.book.url:http://localhost:8081}")
    private String bookServiceUrl;

    /**
     * Issue a new loan
     */
    public LoanDTO issueLoan(Integer bookId, Integer memberId, LocalDate dueDate) {
        log.info("Issuing loan: bookId={}, memberId={}, dueDate={}", bookId, memberId, dueDate);

        // Call Book Service to decrease copies
        try {
            restTemplate.postForObject(
                bookServiceUrl + "/api/books/{id}/decrease?quantity=1",
                null,
                Void.class,
                bookId
            );
        } catch (Exception e) {
            log.error("Failed to decrease book copies", e);
            throw new RuntimeException("Book not available");
        }

        Loan loan = Loan.builder()
                .bookId(bookId)
                .memberId(memberId)
                .loanDate(LocalDate.now())
                .dueDate(dueDate)
                .status("ACTIVE")
                .build();

        Loan savedLoan = loanRepository.save(loan);

        // Publish event
        LoanIssuedEvent event = new LoanIssuedEvent(savedLoan.getId(), bookId, "Book Title", memberId, "Member Name");
        loanEventPublisher.publish(event);

        return toDTO(savedLoan);
    }

    /**
     * Return a loan
     */
    public LoanDTO returnLoan(Integer loanId) {
        log.info("Returning loan: loanId={}", loanId);

        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new RuntimeException("Loan not found"));

        if ("RETURNED".equals(loan.getStatus())) {
            throw new RuntimeException("Loan already returned");
        }

        loan.setReturnDate(LocalDate.now());
        loan.setStatus("RETURNED");

        Loan updatedLoan = loanRepository.save(loan);

        // Call Book Service to increase copies
        try {
            restTemplate.postForObject(
                bookServiceUrl + "/api/books/{id}/increase?quantity=1",
                null,
                Void.class,
                loan.getBookId()
            );
        } catch (Exception e) {
            log.error("Failed to increase book copies", e);
        }

        // Publish event
        LoanReturnedEvent event = new LoanReturnedEvent(updatedLoan.getId(), loan.getBookId(), "Book Title", loan.getMemberId(), "Member Name");
        loanEventPublisher.publish(event);

        return toDTO(updatedLoan);
    }

    /**
     * Get all loans
     */
    @Transactional(readOnly = true)
    public List<LoanDTO> getAllLoans() {
        return loanRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get active loans
     */
    @Transactional(readOnly = true)
    public List<LoanDTO> getActiveLoans() {
        return loanRepository.findActiveLoans().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    /**
     * Get overdue loans
     */
    @Transactional(readOnly = true)
    public List<LoanDTO> getOverdueLoans() {
        return loanRepository.findOverdueLoans().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private LoanDTO toDTO(Loan loan) {
        return LoanDTO.builder()
                .id(loan.getId())
                .bookId(loan.getBookId())
                .memberId(loan.getMemberId())
                .loanDate(loan.getLoanDate())
                .dueDate(loan.getDueDate())
                .returnDate(loan.getReturnDate())
                .status(loan.getStatus())
                .build();
    }
}
