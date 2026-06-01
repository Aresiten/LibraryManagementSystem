package org.example.model.repository;

import org.example.model.entity.Loan;

import java.util.List;
import java.util.Optional;

public interface LoanRepository {

    void save(Loan loan);
    void update(Loan loan);
    void delete(int id);
    Optional<Loan> findById(int id);
    List<Loan> findAll();
    List<Loan> findByMemberId(int memberId);
    List<Loan> findByBookId(int bookId);
    List<Loan> findActive();
    List<Loan> findOverdue();
}
