package org.example.model.util;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Runs once on startup to create the library_db schema and all tables
 * if they do not already exist.
 */
public class SchemaInitializer {

    public static void initialize() {
        try {
            Connection conn = DatabaseConnection.getInstance().getConnection();
            try (Statement st = conn.createStatement()) {

                st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                    "  id            INT AUTO_INCREMENT PRIMARY KEY," +
                    "  username      VARCHAR(100) NOT NULL UNIQUE," +
                    "  password_hash VARCHAR(255) NOT NULL," +
                    "  role          ENUM('VISITOR','LIBRARIAN','ADMINISTRATOR') NOT NULL" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"
                );

                st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS books (" +
                    "  id               INT AUTO_INCREMENT PRIMARY KEY," +
                    "  title            VARCHAR(255) NOT NULL," +
                    "  author           VARCHAR(255) NOT NULL," +
                    "  isbn             VARCHAR(50)," +
                    "  genre            VARCHAR(100)," +
                    "  published_date   DATE," +
                    "  available_copies INT NOT NULL DEFAULT 0," +
                    "  total_copies     INT NOT NULL DEFAULT 0" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"
                );

                st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS members (" +
                    "  id                INT AUTO_INCREMENT PRIMARY KEY," +
                    "  full_name         VARCHAR(255) NOT NULL," +
                    "  email             VARCHAR(255)," +
                    "  phone             VARCHAR(50)," +
                    "  registration_date DATE NOT NULL" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"
                );

                st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS loans (" +
                    "  id          INT AUTO_INCREMENT PRIMARY KEY," +
                    "  book_id     INT NOT NULL," +
                    "  member_id   INT NOT NULL," +
                    "  loan_date   DATE NOT NULL," +
                    "  due_date    DATE NOT NULL," +
                    "  return_date DATE," +
                    "  status      ENUM('ACTIVE','RETURNED','OVERDUE') NOT NULL DEFAULT 'ACTIVE'," +
                    "  CONSTRAINT fk_loan_book   FOREIGN KEY (book_id)   REFERENCES books(id)   ON DELETE RESTRICT," +
                    "  CONSTRAINT fk_loan_member FOREIGN KEY (member_id) REFERENCES members(id) ON DELETE RESTRICT" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;"
                );

                seedDefaultAdmin(conn);
                seedDefaultBooks(conn);
                seedDefaultMembers(conn);
            }
            System.out.println("[SchemaInitializer] Database schema ready.");
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database schema: " + e.getMessage(), e);
        }
    }

    private static void seedDefaultBooks(Connection conn) throws SQLException {
        try (var ps = conn.prepareStatement("SELECT COUNT(*) FROM books");
             var rs = ps.executeQuery()) {
            rs.next();
            if (rs.getInt(1) > 0) return;
        }
        String sql = "INSERT INTO books (title, author, isbn, genre, published_date, available_copies, total_copies) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (var ps = conn.prepareStatement(sql)) {
            Object[][] books = {
                {"A Tale of Two Cities",                     "Charles Dickens",          "9780141439600", "Historical fiction",         "1859-01-01", 5, 5},
                {"The Little Prince",                        "Antoine de Saint-Exupéry", "9780156013987", "Fantasy",                    "1943-04-06", 5, 5},
                {"The Alchemist",                            "Paulo Coelho",             "9780061122415", "Fantasy",                    "1988-01-01", 5, 5},
                {"Harry Potter and the Philosopher's Stone", "J. K. Rowling",            "9780747532699", "Fantasy",                    "1997-06-26", 5, 5},
                {"And Then There Were None",                 "Agatha Christie",          "9780062073488", "Mystery",                    "1939-11-06", 5, 5},
                {"Dream of the Red Chamber",                 "Cao Xueqin",               "9780140442939", "Family saga",                "1791-01-01", 5, 5},
                {"The Hobbit",                               "J. R. R. Tolkien",         "9780261102217", "Fantasy, children's fiction", "1937-09-21", 5, 5},
                {"Alice's Adventures in Wonderland",         "Lewis Carroll",            "9780141321073", "Fantasy, children's fiction", "1865-11-26", 5, 5},
            };
            for (Object[] b : books) {
                ps.setString(1, (String) b[0]);
                ps.setString(2, (String) b[1]);
                ps.setString(3, (String) b[2]);
                ps.setString(4, (String) b[3]);
                ps.setDate  (5, java.sql.Date.valueOf((String) b[4]));
                ps.setInt   (6, (int) b[5]);
                ps.setInt   (7, (int) b[6]);
                ps.addBatch();
            }
            ps.executeBatch();
            System.out.println("[SchemaInitializer] 8 default books inserted.");
        }
    }

    private static void seedDefaultMembers(Connection conn) throws SQLException {
        try (var ps = conn.prepareStatement("SELECT COUNT(*) FROM members");
             var rs = ps.executeQuery()) {
            rs.next();
            if (rs.getInt(1) > 0) return;
        }
        String sql = "INSERT INTO members (full_name, email, phone, registration_date) VALUES (?, ?, ?, ?)";
        java.sql.Date today = java.sql.Date.valueOf(java.time.LocalDate.now());
        try (var ps = conn.prepareStatement(sql)) {
            Object[][] members = {
                {"Andrei Popescu",  "andrei.popescu91@example.com",  "+40 721 345 678"},
                {"Maria Ionescu",   "maria.ionescu88@example.com",   "+40 722 456 789"},
                {"Vlad Dumitrescu", "vlad.dumitrescu95@example.com", "+40 723 567 890"},
                {"Elena Georgescu", "elena.georgescu90@example.com", "+40 724 678 901"},
                {"Mihai Stan",      "mihai.stan87@example.com",      "+40 725 789 012"},
                {"Ioana Marinescu", "ioana.marinescu93@example.com", "+40 726 890 123"},
                {"Radu Petrescu",   "radu.petrescu89@example.com",   "+40 727 901 234"},
                {"Cristina Popa",   "cristina.popa92@example.com",   "+40 728 012 345"},
                {"Alexandru Ilie",  "alex.ilie96@example.com",       "+40 729 123 456"},
                {"Bianca Tudor",    "bianca.tudor94@example.com",    "+40 730 234 567"},
            };
            for (Object[] m : members) {
                ps.setString(1, (String) m[0]);
                ps.setString(2, (String) m[1]);
                ps.setString(3, (String) m[2]);
                ps.setDate  (4, today);
                ps.addBatch();
            }
            ps.executeBatch();
            System.out.println("[SchemaInitializer] 10 default members inserted.");
        }
    }

    private static void seedDefaultAdmin(Connection conn) throws SQLException {
        try (var ps = conn.prepareStatement("SELECT COUNT(*) FROM users WHERE username = 'admin'");
             var rs = ps.executeQuery()) {
            rs.next();
            if (rs.getInt(1) == 0) {
                String hash = PasswordUtil.hashPassword("admin123");
                try (var ins = conn.prepareStatement(
                        "INSERT INTO users (username, password_hash, role) VALUES ('admin', ?, 'ADMINISTRATOR')")) {
                    ins.setString(1, hash);
                    ins.executeUpdate();
                }
                System.out.println("[SchemaInitializer] Default admin created → username: admin  password: admin123");
            }
        }
    }
}
