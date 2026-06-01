SET NAMES utf8mb4;
USE library_member_db;
DROP TABLE IF EXISTS members;
CREATE TABLE members (
  id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL UNIQUE,
  phone VARCHAR(50),
  registration_date DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE INDEX idx_members_full_name ON members(full_name);
CREATE INDEX idx_members_email ON members(email);
INSERT INTO members (id, full_name, email, phone, registration_date) VALUES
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
