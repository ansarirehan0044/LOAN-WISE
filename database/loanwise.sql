-- ============================================================================
-- LoanWise — Underwriting Engine v3
-- MySQL 8 Database Schema
-- ============================================================================

CREATE DATABASE IF NOT EXISTS loanwise
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE loanwise;

-- ----------------------------------------------------------------------------
-- 1. applicants
-- Stores core applicant profile and bank relationship metadata (Wizard Step 1)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS applicants (
  applicant_id       BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name               VARCHAR(150) NOT NULL,
  age                TINYINT UNSIGNED NOT NULL,
  city               VARCHAR(100) NOT NULL DEFAULT '',
  city_tier          ENUM('metro', 'tier2', 'tier3') NOT NULL DEFAULT 'metro',
  customer_type      ENUM('etb', 'ntb') NOT NULL DEFAULT 'ntb',
  etb_vintage_years  DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  etb_products       JSON NULL,
  created_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at         DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (applicant_id),
  INDEX idx_applicants_name (name),
  INDEX idx_applicants_customer_type (customer_type),
  CONSTRAINT chk_applicants_age CHECK (age BETWEEN 18 AND 70)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. loan_applications
-- Stores loan facility and collateral details (Wizard Step 4)
-- One applicant may submit multiple loan applications
-- Created before application-scoped child tables
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS loan_applications (
  application_id      BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  applicant_id        BIGINT UNSIGNED NOT NULL,
  loan_type           ENUM('personal', 'home', 'auto', 'education') NOT NULL DEFAULT 'personal',
  loan_amount         DECIMAL(15,2) NOT NULL,
  tenure_years        DECIMAL(5,2) NOT NULL,
  interest_rate       DECIMAL(5,2) NOT NULL,
  collateral_type     ENUM('none', 'financial', 'residential', 'commercial', 'vehicle') NOT NULL DEFAULT 'none',
  collateral_value    DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  application_date    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  application_status  VARCHAR(40) NOT NULL DEFAULT 'SUBMITTED',
  PRIMARY KEY (application_id),
  INDEX idx_loan_app_applicant_id (applicant_id),
  INDEX idx_loan_app_status (application_status),
  INDEX idx_loan_app_date (application_date),
  CONSTRAINT fk_loan_app_applicant
    FOREIGN KEY (applicant_id) REFERENCES applicants (applicant_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT chk_loan_amount CHECK (loan_amount > 0),
  CONSTRAINT chk_loan_tenure CHECK (tenure_years > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. employment_details
-- Stores employment classification and income metrics per application (Step 2)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS employment_details (
  employment_id           BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  application_id          BIGINT UNSIGNED NOT NULL,
  employment_type         ENUM('salaried', 'self-employed', 'unemployed') NOT NULL DEFAULT 'salaried',
  employer_category       ENUM('govt', 'mnc', 'sme', 'startup') NULL DEFAULT 'mnc',
  current_job_years       DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  total_work_tenure_years DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  monthly_income          DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  other_income            DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  business_vintage_years  DECIMAL(5,2) NOT NULL DEFAULT 0.00,
  annual_turnover         DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  net_profit_margin       DECIMAL(6,2) NOT NULL DEFAULT 0.00,
  itr_growth_yoy          DECIMAL(6,2) NOT NULL DEFAULT 0.00,
  created_at              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (employment_id),
  UNIQUE KEY uk_employment_application_id (application_id),
  CONSTRAINT fk_employment_application
    FOREIGN KEY (application_id) REFERENCES loan_applications (application_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. financial_details
-- Stores fixed obligations, default flag, and co-applicant info per application (Step 3)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS financial_details (
  financial_id                  BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  application_id                BIGINT UNSIGNED NOT NULL,
  monthly_rent                  DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  dependents                    TINYINT UNSIGNED NOT NULL DEFAULT 0,
  existing_emi                  DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  credit_card_emi               DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  other_fixed_obligations       DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  active_loans_count            SMALLINT UNSIGNED NOT NULL DEFAULT 0,
  default_history               ENUM('none', 'settled', 'written_off') NOT NULL DEFAULT 'none',
  has_co_applicant              BOOLEAN NOT NULL DEFAULT FALSE,
  co_applicant_monthly_income   DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  co_applicant_credit_score     SMALLINT UNSIGNED NULL DEFAULT 700,
  co_applicant_default_history  ENUM('none', 'settled', 'written_off') NOT NULL DEFAULT 'none',
  created_at                    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at                    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (financial_id),
  UNIQUE KEY uk_financial_application_id (application_id),
  CONSTRAINT fk_financial_application
    FOREIGN KEY (application_id) REFERENCES loan_applications (application_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT chk_financial_coapp_score
    CHECK (co_applicant_credit_score IS NULL OR co_applicant_credit_score BETWEEN 300 AND 900)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. bureau_cashflow_details
-- Stores bureau hygiene, card utilization, ABB, and liquidity (Wizard Step 5)
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS bureau_cashflow_details (
  bureau_id               BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  application_id          BIGINT UNSIGNED NOT NULL,
  credit_score            SMALLINT UNSIGNED NOT NULL,
  credit_inquiries_6m     SMALLINT UNSIGNED NOT NULL DEFAULT 0,
  max_dpd_12m             SMALLINT UNSIGNED NOT NULL DEFAULT 0,
  max_dpd_24m             SMALLINT UNSIGNED NOT NULL DEFAULT 0,
  credit_card_limit       DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  credit_card_outstanding DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  average_bank_balance    DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  emi_bounces_6m          SMALLINT UNSIGNED NOT NULL DEFAULT 0,
  savings_balance         DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  mutual_funds            DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  fixed_deposits          DECIMAL(15,2) NOT NULL DEFAULT 0.00,
  created_at              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at              DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (bureau_id),
  INDEX idx_bureau_application_id (application_id),
  CONSTRAINT fk_bureau_application
    FOREIGN KEY (application_id) REFERENCES loan_applications (application_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT chk_bureau_credit_score CHECK (credit_score BETWEEN 300 AND 900)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. underwriting_results
-- Stores deterministic v3 underwriting output and structured JSON payloads
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS underwriting_results (
  result_id            BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  application_id       BIGINT UNSIGNED NOT NULL,
  underwriting_version VARCHAR(16) NOT NULL DEFAULT 'v3',
  score                TINYINT UNSIGNED NOT NULL,
  category             ENUM('Excellent', 'Good', 'Fair', 'Poor', 'Rejected') NOT NULL,
  chance_text          TEXT NOT NULL,
  co_applicant_status  ENUM('none', 'blended', 'rejected') NOT NULL DEFAULT 'none',
  metrics_json         JSON NOT NULL,
  factors_json         JSON NOT NULL,
  penalties_json       JSON NOT NULL,
  hard_stops_json      JSON NOT NULL,
  policy_notes_json    JSON NOT NULL,
  result_date          DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (result_id),
  INDEX idx_uw_application_id (application_id),
  INDEX idx_uw_category (category),
  CONSTRAINT fk_uw_application
    FOREIGN KEY (application_id) REFERENCES loan_applications (application_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE,
  CONSTRAINT chk_uw_score CHECK (score BETWEEN 0 AND 100)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. emi_calculations
-- Stores EMI, total interest, and total payment calculations per application
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS emi_calculations (
  calculation_id    BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  application_id    BIGINT UNSIGNED NOT NULL,
  loan_amount       DECIMAL(15,2) NOT NULL,
  interest_rate     DECIMAL(5,2) NOT NULL,
  tenure_years      DECIMAL(5,2) NOT NULL,
  emi               DECIMAL(15,2) NOT NULL,
  total_interest    DECIMAL(15,2) NOT NULL,
  total_payment     DECIMAL(15,2) NOT NULL,
  calculation_date  DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (calculation_id),
  INDEX idx_emi_application_id (application_id),
  CONSTRAINT fk_emi_application
    FOREIGN KEY (application_id) REFERENCES loan_applications (application_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. application_history
-- Audit trail supporting multiple status/action events per loan application
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS application_history (
  history_id          BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  application_id      BIGINT UNSIGNED NOT NULL,
  action_description  VARCHAR(255) NOT NULL,
  previous_status     VARCHAR(40) NULL,
  new_status          VARCHAR(40) NOT NULL,
  action_timestamp    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (history_id),
  INDEX idx_history_application_id (application_id),
  INDEX idx_history_timestamp (action_timestamp),
  CONSTRAINT fk_history_application
    FOREIGN KEY (application_id) REFERENCES loan_applications (application_id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
