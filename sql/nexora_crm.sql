-- ============================================================================
-- NEXORA CRM - MySQL 8.0 Schema Initialization Script
-- Safe to execute on fresh or existing nexora_crm databases (preserves data).
-- Does not insert sample or demo customer records.
-- ============================================================================

CREATE DATABASE IF NOT EXISTS nexora_crm
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE nexora_crm;

CREATE TABLE IF NOT EXISTS admins (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(60) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(30) NOT NULL DEFAULT 'ADMIN',
    active TINYINT(1) NOT NULL DEFAULT 1,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS customers (
    id INT AUTO_INCREMENT PRIMARY KEY,
    customer_code VARCHAR(20) NOT NULL UNIQUE,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NULL,
    mobile VARCHAR(25) NOT NULL,
    address VARCHAR(500) NOT NULL,
    company VARCHAR(120) NULL,
    segment VARCHAR(30) NOT NULL DEFAULT 'STANDARD',
    status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE',
    notes VARCHAR(500) NULL,
    last_login_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_customers_status (status),
    INDEX idx_customers_segment (segment),
    INDEX idx_customers_name (full_name),
    INDEX idx_customers_mobile (mobile),
    INDEX idx_customers_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS activity_logs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    actor_type ENUM('ADMIN', 'CUSTOMER', 'SYSTEM') NOT NULL,
    actor_name VARCHAR(120) NOT NULL,
    action VARCHAR(60) NOT NULL,
    description VARCHAR(500) NOT NULL,
    customer_id INT NULL,
    admin_id INT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_activity_created_at (created_at),
    INDEX idx_activity_customer (customer_id),
    INDEX idx_activity_actor_type (actor_type),
    CONSTRAINT fk_activity_customer FOREIGN KEY (customer_id) REFERENCES customers(id) ON DELETE SET NULL,
    CONSTRAINT fk_activity_admin FOREIGN KEY (admin_id) REFERENCES admins(id) ON DELETE SET NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS app_settings (
    setting_key VARCHAR(80) PRIMARY KEY,
    setting_value VARCHAR(255) NOT NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS automation_rules (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rule_key VARCHAR(60) NOT NULL UNIQUE,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(300) NOT NULL,
    trigger_type VARCHAR(40) NOT NULL,
    condition_expr VARCHAR(200) NOT NULL,
    action_type VARCHAR(60) NOT NULL,
    enabled TINYINT(1) NOT NULL DEFAULT 1,
    last_run_at TIMESTAMP NULL,
    last_status VARCHAR(20) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_automation_rules_trigger (trigger_type),
    INDEX idx_automation_rules_enabled (enabled)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE IF NOT EXISTS automation_runs (
    id INT AUTO_INCREMENT PRIMARY KEY,
    rule_id INT NOT NULL,
    rule_name VARCHAR(120) NOT NULL,
    trigger_type VARCHAR(40) NOT NULL,
    target_ref VARCHAR(120) NULL,
    status ENUM('SUCCESS', 'FAILED', 'SKIPPED') NOT NULL,
    summary VARCHAR(400) NOT NULL,
    error_message VARCHAR(400) NULL,
    executed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_automation_runs_rule (rule_id),
    INDEX idx_automation_runs_time (executed_at),
    CONSTRAINT fk_automation_run_rule FOREIGN KEY (rule_id) REFERENCES automation_rules(id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Initial administrator account is created by DatabaseInitializer from local configuration.

-- Default application settings
INSERT IGNORE INTO app_settings (setting_key, setting_value) VALUES
    ('company_name', 'NEXORA CRM'),
    ('support_email', 'support@nexoracrm.com'),
    ('allow_customer_registration', 'true'),
    ('default_page_size', '8'),
    ('dashboard_widgets', 'kpis,analytics,segments,recent,activity,viewed');

-- Built-in automation rule configurations (no sample customer records)
INSERT IGNORE INTO automation_rules (rule_key, name, description, trigger_type, condition_expr, action_type, enabled) VALUES
    ('AUTO_SEGMENT_BUSINESS', 'Auto-Segment Business Accounts', 'Categorizes new customers with enterprise or company domain keywords into ENTERPRISE or SMB segments.', 'CUSTOMER_CREATED', 'company_present AND segment == STANDARD', 'AUTO_SEGMENT', 1),
    ('WELCOME_REGISTRATION_AUDIT', 'Customer Registration Notification', 'Logs an onboarding audit event and compliance trace whenever a customer completes self-registration.', 'CUSTOMER_REGISTERED', 'portal_enabled == true', 'LOG_NOTIFICATION', 1),
    ('STATUS_TRANSITION_GUARD', 'Status Transition Compliance Log', 'Records automated audit trail entries whenever an account transitions between ACTIVE and INACTIVE.', 'STATUS_CHANGED', 'status IN (ACTIVE, INACTIVE)', 'LOG_NOTIFICATION', 1),
    ('INACTIVE_ACCOUNT_SCAN', 'Inactive Account Identification', 'Scans directory records for INACTIVE accounts and compiles an actionable re-engagement summary.', 'MANUAL_SCHEDULED', 'status == INACTIVE', 'FLAG_INACTIVE', 1),
    ('PORTFOLIO_SUMMARY_REPORT', 'Scheduled Portfolio Health Report', 'Computes live database retention, portal adoption, and segment breakdown metrics.', 'MANUAL_SCHEDULED', 'all_customers', 'PORTFOLIO_REPORT', 1);
