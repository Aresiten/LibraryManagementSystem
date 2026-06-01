-- Library Management System - Microservices database setup
-- MySQL 8.x
--
-- This script creates and seeds the databases used by the microservices version:
--   library_book_db
--   library_member_db
--   library_loan_db
--   library_user_db
--
-- Seed data is based on the old monolith SchemaInitializer defaults:
--   - default admin user: admin / admin123
--   - 8 default books
--   - 10 default members
-- The loan rows are sample demo rows using those seeded book/member IDs.
--
-- IMPORTANT FOR DOCKER:
-- Your docker-compose uses four separate MySQL containers on ports 3306, 3307, 3308, 3309.
-- A single connection to one container cannot create tables inside the other containers.
-- If you run everything in one local MySQL server, you can run this entire file as-is.
-- If you use the current docker-compose, run each database section against its matching container/port.

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- =========================================================
-- 1) BOOK SERVICE DATABASE
-- Docker port: 3306
-- JDBC: jdbc:mysql://localhost:3306/library_book_db
-- =========================================================
CREATE DATABASE IF NOT EXISTS library_book_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE library_book_db;

DROP TABLE IF EXISTS books;

CREATE TABLE books (
  id               INT AUTO_INCREMENT PRIMARY KEY,
  title            VARCHAR(255) NOT NULL,
  author           VARCHAR(255) NOT NULL,
  isbn             VARCHAR(50),
  genre            VARCHAR(100),
  published_date   DATE,
  available_copies INT NOT NULL DEFAULT 0,
  total_copies     INT NOT NULL DEFAULT 0,
  created_at       DATE NOT NULL,
  updated_at       DATE,
  CONSTRAINT chk_books_available_nonnegative CHECK (available_copies >= 0),
  CONSTRAINT chk_books_total_nonnegative CHECK (total_copies >= 0),
  CONSTRAINT chk_books_available_lte_total CHECK (available_copies <= total_copies)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_books_title ON books(title);
CREATE INDEX idx_books_author ON books(author);
CREATE INDEX idx_books_isbn ON books(isbn);

INSERT INTO books
(id, title, author, isbn, genre, published_date, available_copies, total_copies, created_at, updated_at)
VALUES
(1, 'A Tale of Two Cities', 'Charles Dickens', '9780141439600', 'Historical fiction', '1859-01-01', 4, 5, CURRENT_DATE, CURRENT_DATE),
(2, 'The Little Prince', 'Antoine de Saint-Exupéry', '9780156013987', 'Fantasy', '1943-04-06', 5, 5, CURRENT_DATE, CURRENT_DATE),
(3, 'The Alchemist', 'Paulo Coelho', '9780061122415', 'Fantasy', '1988-01-01', 4, 5, CURRENT_DATE, CURRENT_DATE),
(4, 'Harry Potter and the Philosopher''s Stone', 'J. K. Rowling', '9780747532699', 'Fantasy', '1997-06-26', 5, 5, CURRENT_DATE, CURRENT_DATE),
(5, 'And Then There Were None', 'Agatha Christie', '9780062073488', 'Mystery', '1939-11-06', 4, 5, CURRENT_DATE, CURRENT_DATE),
(6, 'Dream of the Red Chamber', 'Cao Xueqin', '9780140442939', 'Family saga', '1791-01-01', 5, 5, CURRENT_DATE, CURRENT_DATE),
(7, 'The Hobbit', 'J. R. R. Tolkien', '9780261102217', 'Fantasy, children''s fiction', '1937-09-21', 5, 5, CURRENT_DATE, CURRENT_DATE),
(8, 'Alice''s Adventures in Wonderland', 'Lewis Carroll', '9780141321073', 'Fantasy, children''s fiction', '1865-11-26', 5, 5, CURRENT_DATE, CURRENT_DATE);

ALTER TABLE books AUTO_INCREMENT = 9;

-- =========================================================
-- 2) MEMBER SERVICE DATABASE
-- Docker port: 3308
-- JDBC: jdbc:mysql://localhost:3308/library_member_db
-- =========================================================
CREATE DATABASE IF NOT EXISTS library_member_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE library_member_db;

DROP TABLE IF EXISTS members;

CREATE TABLE members (
  id                INT AUTO_INCREMENT PRIMARY KEY,
  full_name         VARCHAR(255) NOT NULL,
  email             VARCHAR(255) NOT NULL UNIQUE,
  phone             VARCHAR(50),
  registration_date DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_members_full_name ON members(full_name);
CREATE INDEX idx_members_email ON members(email);

INSERT INTO members
(id, full_name, email, phone, registration_date)
VALUES
(1, 'Andrei Popescu', 'andrei.popescu91@example.com', '+40 721 345 678', CURRENT_DATE),
(2, 'Maria Ionescu', 'maria.ionescu88@example.com', '+40 722 456 789', CURRENT_DATE),
(3, 'Vlad Dumitrescu', 'vlad.dumitrescu95@example.com', '+40 723 567 890', CURRENT_DATE),
(4, 'Elena Georgescu', 'elena.georgescu90@example.com', '+40 724 678 901', CURRENT_DATE),
(5, 'Mihai Stan', 'mihai.stan87@example.com', '+40 725 789 012', CURRENT_DATE),
(6, 'Ioana Marinescu', 'ioana.marinescu93@example.com', '+40 726 890 123', CURRENT_DATE),
(7, 'Radu Petrescu', 'radu.petrescu89@example.com', '+40 727 901 234', CURRENT_DATE),
(8, 'Cristina Popa', 'cristina.popa92@example.com', '+40 728 012 345', CURRENT_DATE),
(9, 'Alexandru Ilie', 'alex.ilie96@example.com', '+40 729 123 456', CURRENT_DATE),
(10, 'Bianca Tudor', 'bianca.tudor94@example.com', '+40 730 234 567', CURRENT_DATE);

ALTER TABLE members AUTO_INCREMENT = 11;

-- =========================================================
-- 3) USER SERVICE DATABASE
-- Docker port: 3309
-- JDBC: jdbc:mysql://localhost:3309/library_user_db
-- =========================================================
CREATE DATABASE IF NOT EXISTS library_user_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE library_user_db;

DROP TABLE IF EXISTS users;

CREATE TABLE users (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  username      VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role          ENUM('VISITOR', 'LIBRARIAN', 'ADMINISTRATOR') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role);

-- Password for all seeded users below is: admin123
-- The original old app generated a BCrypt hash dynamically, so the exact old hash cannot be known from source code.
-- This is a BCrypt-compatible replacement hash for the same plain password.
INSERT INTO users
(id, username, password_hash, role)
VALUES
(1, 'admin',     '$2a$12$20nyiS3.u8YN.jMv0RgSU.wQBJrv9UiO4fFgdGQan58vuPIOnc2hO', 'ADMINISTRATOR'),
(2, 'librarian', '$2a$12$20nyiS3.u8YN.jMv0RgSU.wQBJrv9UiO4fFgdGQan58vuPIOnc2hO', 'LIBRARIAN'),
(3, 'visitor',   '$2a$12$20nyiS3.u8YN.jMv0RgSU.wQBJrv9UiO4fFgdGQan58vuPIOnc2hO', 'VISITOR');

ALTER TABLE users AUTO_INCREMENT = 4;

-- =========================================================
-- 4) LOAN SERVICE DATABASE
-- Docker port: 3307
-- JDBC: jdbc:mysql://localhost:3307/library_loan_db
-- =========================================================
CREATE DATABASE IF NOT EXISTS library_loan_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE library_loan_db;

DROP TABLE IF EXISTS loans;

CREATE TABLE loans (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  book_id     INT NOT NULL,
  member_id   INT NOT NULL,
  loan_date   DATE NOT NULL,
  due_date    DATE NOT NULL,
  return_date DATE,
  status      VARCHAR(20) NOT NULL,
  created_at  DATE NOT NULL,
  updated_at  DATE,
  CONSTRAINT chk_loans_status CHECK (status IN ('ACTIVE', 'RETURNED', 'OVERDUE')),
  CONSTRAINT chk_loans_dates CHECK (due_date >= loan_date),
  CONSTRAINT chk_loans_return_date CHECK (return_date IS NULL OR return_date >= loan_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE INDEX idx_loans_book_id ON loans(book_id);
CREATE INDEX idx_loans_member_id ON loans(member_id);
CREATE INDEX idx_loans_status ON loans(status);
CREATE INDEX idx_loans_due_date ON loans(due_date);

-- In a microservices architecture, loan-service should not have foreign keys to book/member tables,
-- because those tables live in different service databases.
-- These sample rows use seeded IDs from book-service and member-service.
INSERT INTO loans
(id, book_id, member_id, loan_date, due_date, return_date, status, created_at, updated_at)
VALUES
(1, 1, 1, DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY), NULL, 'ACTIVE', CURRENT_DATE, CURRENT_DATE),
(2, 3, 2, DATE_SUB(CURRENT_DATE, INTERVAL 10 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 4 DAY), NULL, 'ACTIVE', CURRENT_DATE, CURRENT_DATE),
(3, 5, 3, DATE_SUB(CURRENT_DATE, INTERVAL 20 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 6 DAY), NULL, 'OVERDUE', CURRENT_DATE, CURRENT_DATE),
(4, 7, 4, DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 16 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 18 DAY), 'RETURNED', CURRENT_DATE, CURRENT_DATE);

ALTER TABLE loans AUTO_INCREMENT = 5;

SET FOREIGN_KEY_CHECKS = 1;

-- =========================================================
-- Quick checks
-- =========================================================
SELECT 'library_book_db.books' AS table_name, COUNT(*) AS rows_count FROM library_book_db.books;
SELECT 'library_member_db.members' AS table_name, COUNT(*) AS rows_count FROM library_member_db.members;
SELECT 'library_user_db.users' AS table_name, COUNT(*) AS rows_count FROM library_user_db.users;
SELECT 'library_loan_db.loans' AS table_name, COUNT(*) AS rows_count FROM library_loan_db.loans;
