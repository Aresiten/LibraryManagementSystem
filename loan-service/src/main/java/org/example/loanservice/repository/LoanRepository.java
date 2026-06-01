package org.example.loanservice.repository;

import org.example.loanservice.entity.Loan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Spring Data JPA Repository for Loan entity
 */
@Repository
public interface LoanRepository extends JpaRepository<Loan, Integer> {

    @Query("SELECT l FROM Loan l WHERE l.status = 'ACTIVE'")
    List<Loan> findActiveLoans();

    @Query("SELECT l FROM Loan l WHERE l.status = 'OVERDUE'")
    List<Loan> findOverdueLoans();

    @Query("SELECT l FROM Loan l WHERE l.memberId = :memberId")
    List<Loan> findByMemberId(@Param("memberId") Integer memberId);

    @Query("SELECT l FROM Loan l WHERE l.bookId = :bookId")
    List<Loan> findByBookId(@Param("bookId") Integer bookId);
}
