
-- Campus Maintenance Management System
-- Database schema
-- MySQL 8.0+

CREATE DATABASE IF NOT EXISTS campus_maintenance
CHARACTER SET utf8mb4
COLLATE utf8mb4_0900_ai_ci;

USE campus_maintenance;

-- 1. USERS TABLE
CREATE TABLE IF NOT EXISTS users (
    user_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) DEFAULT NULL,
    username VARCHAR(100) NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('STUDENT','FACULTY','ADMIN','TECHNICIAN') NOT NULL,
    department VARCHAR(100) DEFAULT NULL,
    roll_no VARCHAR(30) DEFAULT NULL,
    PRIMARY KEY (user_id),
    UNIQUE KEY username (username),
    UNIQUE KEY email (email),
    UNIQUE KEY roll_no (roll_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;


-- 2. TECHNICIANS TABLE
CREATE TABLE IF NOT EXISTS technicians (
    technician_id INT NOT NULL AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(15) DEFAULT NULL,
    specialization VARCHAR(50) DEFAULT NULL,
    availability VARCHAR(20) DEFAULT 'AVAILABLE',
    user_id INT DEFAULT NULL,
    PRIMARY KEY (technician_id),
    UNIQUE KEY user_id (user_id),
    CONSTRAINT fk_technician_user
        FOREIGN KEY (user_id) REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;


-- 3. COMPLAINTS TABLE
CREATE TABLE IF NOT EXISTS complaints (
    complaint_id INT NOT NULL AUTO_INCREMENT,
    user_id INT NOT NULL,
    category VARCHAR(30) NOT NULL,
    description VARCHAR(500) NOT NULL,
    location VARCHAR(150) NOT NULL,
    priority ENUM('LOW','MEDIUM','HIGH','URGENT') DEFAULT 'MEDIUM',
    status ENUM('REPORTED','ASSIGNED','IN_PROGRESS','RESOLVED','CLOSED')
        DEFAULT 'REPORTED',
    technician_id INT DEFAULT NULL,
    created_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL DEFAULT NULL,
    PRIMARY KEY (complaint_id),
    KEY user_id (user_id),
    KEY technician_id (technician_id),
    CONSTRAINT complaints_ibfk_1
        FOREIGN KEY (user_id) REFERENCES users(user_id),
    CONSTRAINT complaints_ibfk_2
        FOREIGN KEY (technician_id)
        REFERENCES technicians(technician_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;


-- 4. FEEDBACK TABLE
CREATE TABLE IF NOT EXISTS feedback (
    feedback_id INT NOT NULL AUTO_INCREMENT,
    complaint_id INT NOT NULL,
    user_id INT NOT NULL,
    rating INT DEFAULT NULL,
    comments VARCHAR(500) DEFAULT NULL,
    PRIMARY KEY (feedback_id),
    KEY complaint_id (complaint_id),
    KEY user_id (user_id),
    CONSTRAINT feedback_ibfk_1
        FOREIGN KEY (complaint_id)
        REFERENCES complaints(complaint_id),
    CONSTRAINT feedback_ibfk_2
        FOREIGN KEY (user_id)
        REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;


-- 5. COMPLAINT HISTORY TABLE
CREATE TABLE IF NOT EXISTS complaint_history (
    history_id INT NOT NULL AUTO_INCREMENT,
    complaint_id INT NOT NULL,
    old_status VARCHAR(30) DEFAULT NULL,
    new_status VARCHAR(30) DEFAULT NULL,
    updated_by INT DEFAULT NULL,
    remarks VARCHAR(500) DEFAULT NULL,
    updated_at TIMESTAMP NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (history_id),
    KEY complaint_id (complaint_id),
    KEY updated_by (updated_by),
    CONSTRAINT complaint_history_ibfk_1
        FOREIGN KEY (complaint_id)
        REFERENCES complaints(complaint_id),
    CONSTRAINT complaint_history_ibfk_2
        FOREIGN KEY (updated_by)
        REFERENCES users(user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4
COLLATE=utf8mb4_0900_ai_ci;
