-- Run once as a MySQL administrator. Replace the placeholder before execution.
CREATE DATABASE IF NOT EXISTS netflix_clone
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'netflix_app'@'localhost'
    IDENTIFIED BY 'CHANGE_THIS_LOCAL_PASSWORD';
CREATE USER IF NOT EXISTS 'netflix_app'@'127.0.0.1'
    IDENTIFIED BY 'CHANGE_THIS_LOCAL_PASSWORD';

GRANT ALL PRIVILEGES ON netflix_clone.* TO 'netflix_app'@'localhost';
GRANT ALL PRIVILEGES ON netflix_clone.* TO 'netflix_app'@'127.0.0.1';
