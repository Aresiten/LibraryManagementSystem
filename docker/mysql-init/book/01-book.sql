SET NAMES utf8mb4;
USE library_book_db;
DROP TABLE IF EXISTS books;
CREATE TABLE books (
  id INT AUTO_INCREMENT PRIMARY KEY,
  title VARCHAR(255) NOT NULL,
  author VARCHAR(255) NOT NULL,
  isbn VARCHAR(50),
  genre VARCHAR(100),
  published_date DATE,
  available_copies INT NOT NULL DEFAULT 0,
  total_copies INT NOT NULL DEFAULT 0,
  created_at DATE NOT NULL,
  updated_at DATE,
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
