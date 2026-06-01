package org.example.loanservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.common.dto.LoanDTO;
import org.example.loanservice.service.LoanService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

/**
 * REST Controller for Loan Microservice
 */
@RestController
@RequestMapping("/api/loans")
@Tag(name = "Loans", description = "Loan Management API")
@Slf4j
@RequiredArgsConstructor
public class LoanController {

    private final LoanService loanService;

    @GetMapping
    @Operation(summary = "Get all loans")
    public ResponseEntity<List<LoanDTO>> getAllLoans() {
        log.info("GET /api/loans");
        return ResponseEntity.ok(loanService.getAllLoans());
    }

    @GetMapping("/active")
    @Operation(summary = "Get active loans")
    public ResponseEntity<List<LoanDTO>> getActiveLoans() {
        log.info("GET /api/loans/active");
        return ResponseEntity.ok(loanService.getActiveLoans());
    }

    @GetMapping("/overdue")
    @Operation(summary = "Get overdue loans")
    public ResponseEntity<List<LoanDTO>> getOverdueLoans() {
        log.info("GET /api/loans/overdue");
        return ResponseEntity.ok(loanService.getOverdueLoans());
    }

    @PostMapping
    @Operation(summary = "Issue a new loan")
    public ResponseEntity<LoanDTO> issueLoan(
            @RequestParam Integer bookId,
            @RequestParam Integer memberId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dueDate) {
        log.info("POST /api/loans - bookId={}, memberId={}", bookId, memberId);
        LoanDTO loanDTO = loanService.issueLoan(bookId, memberId, dueDate);
        return new ResponseEntity<>(loanDTO, HttpStatus.CREATED);
    }

    @PutMapping("/{id}/return")
    @Operation(summary = "Return a loan")
    public ResponseEntity<LoanDTO> returnLoan(@PathVariable Integer id) {
        log.info("PUT /api/loans/{}/return", id);
        return ResponseEntity.ok(loanService.returnLoan(id));
    }
}
