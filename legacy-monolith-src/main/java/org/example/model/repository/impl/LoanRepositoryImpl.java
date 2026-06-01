package org.example.model.repository.impl;

import org.example.model.entity.Loan;
import org.example.model.repository.LoanRepository;
import org.example.model.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class LoanRepositoryImpl implements LoanRepository {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    private Loan mapRow(ResultSet rs) throws SQLException {
        Loan l = new Loan();
        l.setId(rs.getInt("id"));
        l.setBookId(rs.getInt("book_id"));
        l.setMemberId(rs.getInt("member_id"));
        Date ld = rs.getDate("loan_date");
        l.setLoanDate(ld != null ? ld.toLocalDate() : null);
        Date dd = rs.getDate("due_date");
        l.setDueDate(dd != null ? dd.toLocalDate() : null);
        Date rd = rs.getDate("return_date");
        l.setReturnDate(rd != null ? rd.toLocalDate() : null);
        l.setStatus(Loan.Status.valueOf(rs.getString("status")));
        // Convenience fields from JOIN (may be null if not using JOIN query)
        try { l.setBookTitle(rs.getString("book_title")); } catch (SQLException ignored) {}
        try { l.setMemberName(rs.getString("member_name")); } catch (SQLException ignored) {}
        return l;
    }

    private static final String SELECT_WITH_NAMES =
            "SELECT l.*, b.title AS book_title, m.full_name AS member_name " +
            "FROM loans l " +
            "JOIN books b ON l.book_id = b.id " +
            "JOIN members m ON l.member_id = m.id ";

    @Override
    public void save(Loan loan) {
        String sql = "INSERT INTO loans (book_id, member_id, loan_date, due_date, return_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getMemberId());
            ps.setDate(3, Date.valueOf(loan.getLoanDate()));
            ps.setDate(4, Date.valueOf(loan.getDueDate()));
            ps.setDate(5, loan.getReturnDate() != null ? Date.valueOf(loan.getReturnDate()) : null);
            ps.setString(6, loan.getStatus().name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) loan.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving loan: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Loan loan) {
        String sql = "UPDATE loans SET book_id=?, member_id=?, loan_date=?, due_date=?, return_date=?, status=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setInt(1, loan.getBookId());
            ps.setInt(2, loan.getMemberId());
            ps.setDate(3, Date.valueOf(loan.getLoanDate()));
            ps.setDate(4, Date.valueOf(loan.getDueDate()));
            ps.setDate(5, loan.getReturnDate() != null ? Date.valueOf(loan.getReturnDate()) : null);
            ps.setString(6, loan.getStatus().name());
            ps.setInt(7, loan.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating loan: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        try (PreparedStatement ps = getConn().prepareStatement("DELETE FROM loans WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting loan: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Loan> findById(int id) {
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_WITH_NAMES + "WHERE l.id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return Optional.of(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding loan: " + e.getMessage(), e);
        }
        return Optional.empty();
    }

    @Override
    public List<Loan> findAll() {
        List<Loan> result = new ArrayList<>();
        try (Statement st = getConn().createStatement();
             ResultSet rs = st.executeQuery(SELECT_WITH_NAMES + "ORDER BY l.loan_date DESC")) {
            while (rs.next()) result.add(mapRow(rs));
        } catch (SQLException e) {
            throw new RuntimeException("Error listing loans: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public List<Loan> findByMemberId(int memberId) {
        List<Loan> result = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_WITH_NAMES + "WHERE l.member_id=? ORDER BY l.loan_date DESC")) {
            ps.setInt(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding loans by member: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public List<Loan> findByBookId(int bookId) {
        List<Loan> result = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_WITH_NAMES + "WHERE l.book_id=? ORDER BY l.loan_date DESC")) {
            ps.setInt(1, bookId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding loans by book: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public List<Loan> findActive() {
        List<Loan> result = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(SELECT_WITH_NAMES + "WHERE l.status='ACTIVE' ORDER BY l.due_date ASC")) {
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding active loans: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public List<Loan> findOverdue() {
        List<Loan> result = new ArrayList<>();
        String sql = SELECT_WITH_NAMES + "WHERE l.status='ACTIVE' AND l.due_date < ? ORDER BY l.due_date ASC";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding overdue loans: " + e.getMessage(), e);
        }
        return result;
    }
}
