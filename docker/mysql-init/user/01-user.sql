SET NAMES utf8mb4;
USE library_user_db;
DROP TABLE IF EXISTS users;
CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  role ENUM('VISITOR', 'LIBRARIAN', 'ADMINISTRATOR') NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
CREATE INDEX idx_users_username ON users(username);
CREATE INDEX idx_users_role ON users(role);
INSERT INTO users (id, username, password_hash, role) VALUES
(1, 'admin', '$2a$12$20nyiS3.u8YN.jMv0RgSU.wQBJrv9UiO4fFgdGQan58vuPIOnc2hO', 'ADMINISTRATOR'),
(2, 'librarian', '$2a$12$20nyiS3.u8YN.jMv0RgSU.wQBJrv9UiO4fFgdGQan58vuPIOnc2hO', 'LIBRARIAN'),
(3, 'visitor', '$2a$12$20nyiS3.u8YN.jMv0RgSU.wQBJrv9UiO4fFgdGQan58vuPIOnc2hO', 'VISITOR');
ALTER TABLE users AUTO_INCREMENT = 4;
