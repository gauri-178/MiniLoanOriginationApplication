CREATE DATABASE IF NOT EXISTS loan_origination_db;
USE loan_origination_db;

CREATE TABLE `customer` (
    `customer_id` INT NOT NULL AUTO_INCREMENT,
    `name` VARCHAR(100) NOT NULL,
    `date_of_birth` DATE NOT NULL,
    `mobile` VARCHAR(10) NOT NULL,
    `address` VARCHAR(255) DEFAULT NULL,
    `kyc_details` VARCHAR(500) DEFAULT NULL,
    PRIMARY KEY (`customer_id`),
    UNIQUE KEY `mobile` (`mobile`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE `loan_application` (
    `application_id` INT NOT NULL AUTO_INCREMENT,
    `application_number` VARCHAR(30) NOT NULL,
    `customer_id` INT NOT NULL,
    `product` VARCHAR(20) NOT NULL,
    `branch_code` VARCHAR(20) DEFAULT NULL,
    `branch_name` VARCHAR(100) DEFAULT NULL,
    `requested_amount` DECIMAL(15,2) NOT NULL,
    `tenure_months` INT NOT NULL,
    `monthly_income` DECIMAL(15,2) NOT NULL,
    `existing_monthly_obligations` DECIMAL(15,2) NOT NULL,
    `annual_interest_rate` DECIMAL(5,2) NOT NULL,
    `proposed_emi` DECIMAL(15,2) DEFAULT NULL,
    `foir_percentage` DECIMAL(6,2) DEFAULT NULL,
    `eligible` TINYINT(1) DEFAULT NULL,
    `eligibility_reasons` TEXT,
    `status` VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `submitted_at` DATETIME DEFAULT NULL,
    `decided_at` DATETIME DEFAULT NULL,
    `reviewer_code` VARCHAR(30) DEFAULT NULL,
    `decision_reason` VARCHAR(500) DEFAULT NULL,
    PRIMARY KEY (`application_id`),
    UNIQUE KEY `application_number` (`application_number`),
    KEY `fk_application_customer` (`customer_id`),
    CONSTRAINT `fk_application_customer`
        FOREIGN KEY (`customer_id`) REFERENCES `customer` (`customer_id`),
    CONSTRAINT `chk_application_status`
        CHECK (`status` IN (
            'DRAFT', 'UNDER_REVIEW', 'APPROVED', 'REJECTED',
            'DISBURSED', 'CORE_BANKING_PUSH', 'EXIT'
        )),
    CONSTRAINT `chk_product`
        CHECK (`product` IN ('PERSONAL', 'EDUCATION'))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE `disbursement` (
    `disbursement_id` INT NOT NULL AUTO_INCREMENT,
    `application_id` INT NOT NULL,
    `reference` VARCHAR(50) NOT NULL,
    `amount` DECIMAL(15,2) NOT NULL,
    `disbursed_at` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`disbursement_id`),
    UNIQUE KEY `application_id` (`application_id`),
    UNIQUE KEY `reference` (`reference`),
    CONSTRAINT `fk_disbursement_application`
        FOREIGN KEY (`application_id`)
        REFERENCES `loan_application` (`application_id`),
    CONSTRAINT `chk_disbursement_amount`
        CHECK (`amount` > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE `application_history` (
    `history_id` INT NOT NULL AUTO_INCREMENT,
    `application_id` INT NOT NULL,
    `action` VARCHAR(50) NOT NULL,
    `old_status` VARCHAR(30) DEFAULT NULL,
    `new_status` VARCHAR(30) NOT NULL,
    `performed_by` VARCHAR(50) NOT NULL,
    `performed_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    `remarks` VARCHAR(500) DEFAULT NULL,
    PRIMARY KEY (`history_id`),
    KEY `fk_history_application` (`application_id`),
    CONSTRAINT `fk_history_application`
        FOREIGN KEY (`application_id`)
        REFERENCES `loan_application` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE `system_alert` (
    `alert_id` INT NOT NULL AUTO_INCREMENT,
    `application_id` INT NOT NULL,
    `alert_type` VARCHAR(50) NOT NULL,
    `created_at` DATETIME DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (`alert_id`),
    UNIQUE KEY `uq_application_alert` (`application_id`, `alert_type`),
    CONSTRAINT `fk_alert_application`
        FOREIGN KEY (`application_id`)
        REFERENCES `loan_application` (`application_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;


CREATE TABLE `utility_run` (
    `run_id` INT NOT NULL AUTO_INCREMENT,
    `started_at` DATETIME NOT NULL,
    `completed_at` DATETIME DEFAULT NULL,
    `result` VARCHAR(30) DEFAULT NULL,
    `applications_processed` INT DEFAULT 0,
    `alerts_created` INT DEFAULT 0,
    `error_message` TEXT,
    PRIMARY KEY (`run_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;



CREATE TABLE `ng_core_banking` (
    `application_id` INT NOT NULL,
    `customer_id` INT NOT NULL,
    `customer_name` VARCHAR(100) NOT NULL,
    `address` VARCHAR(255) NOT NULL,
    `dob` DATE NOT NULL,
    `kyc_details` VARCHAR(500) NOT NULL,
    `approved_amount` DECIMAL(15,2) NOT NULL,
    `disbursed_amount` DECIMAL(15,2) NOT NULL,
    `disbursed_date` DATETIME NOT NULL,
    PRIMARY KEY (`application_id`),
    KEY `customer_id` (`customer_id`),
    CONSTRAINT `ng_core_banking_ibfk_1`
        FOREIGN KEY (`application_id`)
        REFERENCES `loan_application` (`application_id`),
    CONSTRAINT `ng_core_banking_ibfk_2`
        FOREIGN KEY (`customer_id`)
        REFERENCES `customer` (`customer_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
