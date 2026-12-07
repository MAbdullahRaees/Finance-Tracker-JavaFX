-- ============================================================
-- Finance Tracker Database Setup Script
-- Database: finance_tracker_db
-- ============================================================

CREATE DATABASE IF NOT EXISTS finance_tracker_db;
USE finance_tracker_db;

-- ============================================================
-- TABLE: users
-- ============================================================
CREATE TABLE IF NOT EXISTS users (
    user_id      INT AUTO_INCREMENT PRIMARY KEY,
    full_name    VARCHAR(100) NOT NULL,
    email        VARCHAR(150) NOT NULL UNIQUE,
    username     VARCHAR(50)  NOT NULL UNIQUE,
    password     VARCHAR(255) NOT NULL,           -- store hashed
    phone        VARCHAR(20),
    profile_pic  LONGBLOB,
    currency     VARCHAR(10)  DEFAULT 'PKR',
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- ============================================================
-- TABLE: income
-- ============================================================
CREATE TABLE IF NOT EXISTS income (
    income_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT          NOT NULL,
    amount       DECIMAL(15,2) NOT NULL,
    source       VARCHAR(100) NOT NULL,
    income_date  DATE         NOT NULL,
    description  TEXT,
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_income_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE: expenses
-- ============================================================
CREATE TABLE IF NOT EXISTS expenses (
    expense_id   INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT          NOT NULL,
    amount       DECIMAL(15,2) NOT NULL,
    category     ENUM('Food','Transport','Bills','Shopping',
                       'Education','Health','Entertainment','Other') NOT NULL,
    expense_date DATE         NOT NULL,
    description  TEXT,
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_expense_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- ============================================================
-- TABLE: budgets
-- ============================================================
CREATE TABLE IF NOT EXISTS budgets (
    budget_id    INT AUTO_INCREMENT PRIMARY KEY,
    user_id      INT          NOT NULL,
    category     ENUM('Food','Transport','Bills','Shopping',
                       'Education','Health','Entertainment','Other') NOT NULL,
    amount       DECIMAL(15,2) NOT NULL,
    month        INT          NOT NULL CHECK (month BETWEEN 1 AND 12),
    year         INT          NOT NULL,
    created_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP,
    updated_at   TIMESTAMP    DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_budget_user FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_budget UNIQUE (user_id, category, month, year)
);

-- ============================================================
-- INDEXES for performance
-- ============================================================
CREATE INDEX idx_income_user_date    ON income  (user_id, income_date);
CREATE INDEX idx_expense_user_date   ON expenses(user_id, expense_date);
CREATE INDEX idx_budget_user_period  ON budgets (user_id, month, year);

-- ============================================================
-- Sample data (optional – remove in production)
-- ============================================================
-- Password below = "Admin@123" hashed via SHA-256
INSERT INTO users (full_name, email, username, password, phone, currency)
VALUES ('Admin User', 'admin@finance.com', 'admin',
        SHA2('Admin@123', 256), '+92-300-0000000', 'PKR');
