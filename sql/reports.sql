-- MINI LOAN ORIGINATION APPLICATION
-- REPORT QUERIES | Database: loan_origination_db
-- All disbursement reports take start_date and end_date (inclusive).

USE loan_origination_db;

-- REPORT 1: APPLICATION REGISTER
-- Parameters: product, product, status, status. Pass NULL to skip a filter.
SELECT
    la.application_number, c.name AS customer_name, la.product,
    la.requested_amount, la.proposed_emi, la.status, la.submitted_at
FROM loan_application la
JOIN customer c ON la.customer_id = c.customer_id
WHERE (? IS NULL OR la.product = ?)
  AND (? IS NULL OR la.status = ?)
ORDER BY la.created_at DESC;


-- REPORT 2A: PRODUCT PIPELINE
SELECT product, status,
       COUNT(*) AS application_count,
       SUM(requested_amount) AS total_requested_amount
FROM loan_application
GROUP BY product, status
ORDER BY product, status;

-- REPORT 2B: BRANCH-WISE PRODUCT PIPELINE
SELECT branch_code, branch_name, product,
       COUNT(*) AS application_count,
       SUM(requested_amount) AS total_requested_amount
FROM loan_application
GROUP BY branch_code, branch_name, product
ORDER BY branch_code, product;


-- REPORT 3A: DAILY DISBURSEMENT | Parameters: start_date, end_date
SELECT DATE(disbursed_at) AS disbursement_date,
       COUNT(*) AS disbursement_count,
       SUM(amount) AS total_disbursed_amount
FROM disbursement
WHERE DATE(disbursed_at) BETWEEN ? AND ?
GROUP BY DATE(disbursed_at)
ORDER BY disbursement_date;

-- REPORT 3B: DAILY BRANCH-WISE DISBURSEMENT | Parameters: start_date, end_date
SELECT DATE(d.disbursed_at) AS disbursement_date,
       la.branch_code, la.branch_name,
       COUNT(d.disbursement_id) AS disbursement_count,
       SUM(d.amount) AS total_disbursed_amount
FROM disbursement d
JOIN loan_application la ON d.application_id = la.application_id
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY DATE(d.disbursed_at), la.branch_code, la.branch_name
ORDER BY disbursement_date, la.branch_code;

-- REPORT 3C: MONTHLY DISBURSEMENT | Parameters: start_date, end_date
SELECT YEAR(disbursed_at) AS disbursement_year,
       MONTH(disbursed_at) AS disbursement_month,
       COUNT(*) AS disbursement_count,
       SUM(amount) AS total_disbursed_amount
FROM disbursement
WHERE DATE(disbursed_at) BETWEEN ? AND ?
GROUP BY YEAR(disbursed_at), MONTH(disbursed_at)
ORDER BY disbursement_year, disbursement_month;

-- REPORT 3D: MONTHLY BRANCH-WISE DISBURSEMENT | Parameters: start_date, end_date
SELECT YEAR(d.disbursed_at) AS disbursement_year,
       MONTH(d.disbursed_at) AS disbursement_month,
       la.branch_code, la.branch_name,
       COUNT(d.disbursement_id) AS disbursement_count,
       SUM(d.amount) AS total_disbursed_amount
FROM disbursement d
JOIN loan_application la ON d.application_id = la.application_id
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY YEAR(d.disbursed_at), MONTH(d.disbursed_at),
         la.branch_code, la.branch_name
ORDER BY disbursement_year, disbursement_month, la.branch_code;

-- REPORT 3E: QUARTERLY DISBURSEMENT | Parameters: start_date, end_date
SELECT YEAR(disbursed_at) AS disbursement_year,
       QUARTER(disbursed_at) AS disbursement_quarter,
       COUNT(*) AS disbursement_count,
       SUM(amount) AS total_disbursed_amount
FROM disbursement
WHERE DATE(disbursed_at) BETWEEN ? AND ?
GROUP BY YEAR(disbursed_at), QUARTER(disbursed_at)
ORDER BY disbursement_year, disbursement_quarter;

-- REPORT 3F: QUARTERLY BRANCH-WISE DISBURSEMENT | Parameters: start_date, end_date
SELECT YEAR(d.disbursed_at) AS disbursement_year,
       QUARTER(d.disbursed_at) AS disbursement_quarter,
       la.branch_code, la.branch_name,
       COUNT(d.disbursement_id) AS disbursement_count,
       SUM(d.amount) AS total_disbursed_amount
FROM disbursement d
JOIN loan_application la ON d.application_id = la.application_id
WHERE DATE(d.disbursed_at) BETWEEN ? AND ?
GROUP BY YEAR(d.disbursed_at), QUARTER(d.disbursed_at),
         la.branch_code, la.branch_name
ORDER BY disbursement_year, disbursement_quarter, la.branch_code;


-- REPORT 4: OVERDUE REVIEWS (more than 2 calendar days)
SELECT la.application_number, c.name AS customer_name,
       la.requested_amount,
       DATEDIFF(CURDATE(), DATE(la.submitted_at)) AS days_waiting
FROM loan_application la
JOIN customer c ON la.customer_id = c.customer_id
WHERE la.status = 'UNDER_REVIEW'
  AND DATEDIFF(CURDATE(), DATE(la.submitted_at)) > 2
ORDER BY days_waiting DESC;


-- REPORT 5: CUSTOMERS WITHOUT DISBURSEMENT
SELECT c.customer_id, c.name AS customer_name, c.mobile
FROM customer c
WHERE EXISTS (
    SELECT 1 FROM loan_application la
    WHERE la.customer_id = c.customer_id
)
AND NOT EXISTS (
    SELECT 1
    FROM loan_application la
    JOIN disbursement d ON la.application_id = d.application_id
    WHERE la.customer_id = c.customer_id
);


-- REPORT 6: REPEAT APPLICANTS
SELECT c.customer_id, c.name AS customer_name,
       COUNT(la.application_id) AS application_count,
       SUM(la.requested_amount) AS total_requested_amount
FROM customer c
JOIN loan_application la ON c.customer_id = la.customer_id
GROUP BY c.customer_id, c.name
HAVING COUNT(la.application_id) > 1
ORDER BY application_count DESC;
