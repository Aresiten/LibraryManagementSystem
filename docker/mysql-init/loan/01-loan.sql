SET NAMES utf8mb4;
USE library_loan_db;
DROP TABLE IF EXISTS loans;
CREATE TABLE loans (
  id INT AUTO_INCREMENT PRIMARY KEY,
  book_id INT NOT NULL,
  member_id INT NOT NULL,
  loan_date DATE NOT NULL,
  due_date DATE NOT NULL,
  return_date DATE,
  status VARCHAR(20) NOT NULL,
  created_at DATE NOT NULL,
  updated_at DATE,
  CONSTRAINT chk_loans_status CHECK (status IN ('ACTIVE', 'RETURNED', 'OVERDUE')),
  CONSTRAINT chk_loans_dates CHECK (due_date >= loan_date),
  CONSTRAINT chk_loans_return_date CHECK (return_date IS NULL OR return_date >= loan_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE INDEX idx_loans_book_id ON loans(book_id);
CREATE INDEX idx_loans_member_id ON loans(member_id);
CREATE INDEX idx_loans_status ON loans(status);
CREATE INDEX idx_loans_due_date ON loans(due_date);
INSERT INTO loans (id, book_id, member_id, loan_date, due_date, return_date, status, created_at, updated_at) VALUES
(1, 1, 1, DATE_SUB(CURRENT_DATE, INTERVAL 7 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 7 DAY), NULL, 'ACTIVE', CURRENT_DATE, CURRENT_DATE),
(2, 3, 2, DATE_SUB(CURRENT_DATE, INTERVAL 10 DAY), DATE_ADD(CURRENT_DATE, INTERVAL 4 DAY), NULL, 'ACTIVE', CURRENT_DATE, CURRENT_DATE),
(3, 5, 3, DATE_SUB(CURRENT_DATE, INTERVAL 20 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 6 DAY), NULL, 'OVERDUE', CURRENT_DATE, CURRENT_DATE),
(4, 7, 4, DATE_SUB(CURRENT_DATE, INTERVAL 30 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 16 DAY), DATE_SUB(CURRENT_DATE, INTERVAL 18 DAY), 'RETURNED', CURRENT_DATE, CURRENT_DATE);
ALTER TABLE loans AUTO_INCREMENT = 5;
