package org.example.model.repository.impl;

import org.example.model.entity.Book;
import org.example.model.repository.BookRepository;
import org.example.model.util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BookRepositoryImpl implements BookRepository {

    private Connection getConn() throws SQLException {
        return DatabaseConnection.getInstance().getConnection();
    }

    private Book mapRow(ResultSet rs) throws SQLException {
        Book b = new Book();
        b.setId(rs.getInt("id"));
        b.setTitle(rs.getString("title"));
        b.setAuthor(rs.getString("author"));
        b.setIsbn(rs.getString("isbn"));
        b.setGenre(rs.getString("genre"));
        Date pd = rs.getDate("published_date");
        b.setPublishedDate(pd != null ? pd.toLocalDate() : null);
        b.setAvailableCopies(rs.getInt("available_copies"));
        b.setTotalCopies(rs.getInt("total_copies"));
        return b;
    }

    @Override
    public void save(Book book) {
        String sql = "INSERT INTO books (title, author, isbn, genre, published_date, available_copies, total_copies) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = getConn().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getGenre());
            ps.setDate(5, book.getPublishedDate() != null ? Date.valueOf(book.getPublishedDate()) : null);
            ps.setInt(6, book.getAvailableCopies());
            ps.setInt(7, book.getTotalCopies());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) book.setId(keys.getInt(1));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error saving book: " + e.getMessage(), e);
        }
    }

    @Override
    public void update(Book book) {
        String sql = "UPDATE books SET title=?, author=?, isbn=?, genre=?, published_date=?, available_copies=?, total_copies=? WHERE id=?";
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getIsbn());
            ps.setString(4, book.getGenre());
            ps.setDate(5, book.getPublishedDate() != null ? Date.valueOf(book.getPublishedDate()) : null);
            ps.setInt(6, book.getAvailableCopies());
            ps.setInt(7, book.getTotalCopies());
            ps.setInt(8, book.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error updating book: " + e.getMessage(), e);
        }
    }

    @Override
    public void delete(int id) {
        try (PreparedStatement ps = getConn().prepareStatement("DELETE FROM books WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Error deleting book: " + e.getMessage(), e);
        }
    }

    @Override
    public Book findById(int id) {
        try (PreparedStatement ps = getConn().prepareStatement("SELECT * FROM books WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding book: " + e.getMessage(), e);
        }
        return null;
    }

    @Override
    public List<Book> findAll() {
        return search("", "title", true);
    }

    @Override
    public List<Book> findByTitle(String title) {
        return search(title, "title", true);
    }

    @Override
    public List<Book> findByAuthor(String author) {
        List<Book> result = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(
                "SELECT * FROM books WHERE author LIKE ? ORDER BY author ASC")) {
            ps.setString(1, "%" + author + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding books by author: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public List<Book> findByGenre(String genre) {
        List<Book> result = new ArrayList<>();
        try (PreparedStatement ps = getConn().prepareStatement(
                "SELECT * FROM books WHERE genre LIKE ? ORDER BY title ASC")) {
            ps.setString(1, "%" + genre + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error finding books by genre: " + e.getMessage(), e);
        }
        return result;
    }

    @Override
    public List<Book> search(String keyword, String sortColumn, boolean ascending) {
        List<Book> result = new ArrayList<>();
        String allowedColumns = "title|author|published_date|genre";
        if (!sortColumn.matches(allowedColumns)) sortColumn = "title";
        String direction = ascending ? "ASC" : "DESC";
        String sql = "SELECT * FROM books WHERE (title LIKE ? OR author LIKE ?) ORDER BY " + sortColumn + " " + direction;
        try (PreparedStatement ps = getConn().prepareStatement(sql)) {
            String like = "%" + keyword + "%";
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Error searching books: " + e.getMessage(), e);
        }
        return result;
    }
}
