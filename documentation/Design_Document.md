# Mini Loan Origination Application
## Software Design Document

### 1. Project Overview

The Mini Loan Origination Application is a Java-based, menu-driven console application developed for the Newgen Java and SQL Campus Assignment. It manages the loan origination lifecycle, from customer registration and loan application creation through eligibility assessment, review, disbursement and transfer to a simulated Core Banking system.

The application supports PERSONAL and EDUCATION loan products and demonstrates Java object-oriented programming, JDBC database access, SQL reporting, financial calculations, transaction handling and scheduled utilities.

### 2. Technology Stack

- **Programming Language:** Java 17
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **Build Tool:** Maven
- **Testing Framework:** JUnit
- **IDE:** Visual Studio Code
- **Database Tool:** MySQL Workbench

### 3. System Architecture

The application follows a layered architecture to separate user interaction, business rules and database operations.

- **Model Layer:** Represents application entities such as `Customer` and `LoanApplication`.
- **Console Layer:** Provides menu-driven interaction and collects user input.
- **Service Layer:** Implements business logic, input validation, eligibility assessment, financial calculations and workflow operations.
- **DAO Layer:** Performs database operations using JDBC and prepared statements.
- **Utility Layer:** Handles scheduled tasks, CSV generation, overdue-alert processing and Core Banking data processing.
- **Configuration Layer:** Manages database connectivity and connection settings.

This separation improves maintainability and keeps database access separate from business logic.

### 4. Main Functional Modules

1. **Customer Registration:** Registers customers with personal details, date of birth, mobile number, address and KYC information.
2. **Customer Search:** Searches for customer records using supported customer details.
3. **Loan Application:** Creates and submits PERSONAL or EDUCATION loan applications.
4. **Eligibility Assessment:** Validates product and customer rules and calculates EMI and FOIR.
5. **Loan Review:** Allows reviewers to approve or reject applications under review.
6. **Loan Disbursement:** Disburses approved loans and generates a unique disbursement reference.
7. **Core Banking Integration:** Transfers disbursement and customer details into the simulated `NG_CORE_BANKING` table.
8. **Overdue Alert Generation:** Identifies applications awaiting review beyond the allowed period and creates alerts.
9. **Pending Review Utility:** Generates pending-review CSV reports and supports manual and scheduled execution.
10. **Loan Reports:** Provides application, product pipeline, disbursement, overdue-review and customer reports through the application menu. Additional monthly and quarterly disbursement SQL queries are included in `sql/reports.sql`.

### 5. Loan Eligibility Rules

#### PERSONAL Loan

- Loan amount: ₹50,000–₹5,00,000
- Tenure: 12–60 months
- Minimum monthly income: ₹20,000
- Annual interest rate: 12%

#### EDUCATION Loan

- Loan amount: ₹1,00,000–₹10,00,000
- Tenure: 12–84 months
- Minimum monthly income: ₹15,000
- Annual interest rate: 10%
- Co-borrower is not supported.

#### Additional Validations

- Customer age must be between 21 and 60 years on the submission date.
- Date of birth cannot be in the future.
- Mobile number must contain exactly 10 digits and be unique.
- Monthly income must be positive.
- Existing monthly obligations cannot be negative.
- Only one active application per customer and loan product is allowed. Active statuses are `DRAFT`, `UNDER_REVIEW` and `APPROVED`.

### 6. Financial Calculations

#### EMI Calculation

EMI is calculated using the standard reducing-balance formula:

\[
EMI = rac{P 	imes r 	imes (1+r)^n}{(1+r)^n-1}
\]

Where:

- P = Principal loan amount
- r = Monthly interest rate (annual interest rate divided by 12)
- n = Loan tenure in months

#### FOIR Calculation

\[
FOIR(\%) = rac{Existing\ Monthly\ Obligations + EMI}{Monthly\ Net\ Income} 	imes 100
\]

An application passes the FOIR eligibility check when the calculated FOIR is less than or equal to 50%.

Financial calculations use Java `BigDecimal` to support accurate monetary calculations and rounding.

### 7. Application Workflow

The application follows this status flow:

`DRAFT → UNDER_REVIEW → APPROVED / REJECTED`

An approved application proceeds through:

`APPROVED → DISBURSED → CORE_BANKING_PUSH → EXIT`

The application uses `APPROVED` as its internal status for a successful credit-review decision and `DISBURSED` for the completed disbursement stage.

An application that fails eligibility checks is not eligible for approval; the applicable eligibility reasons are recorded. A reviewer rejection is recorded with a decision reason.

### 8. Database Design

The application uses the following seven MySQL tables:

- **customer:** Stores customer personal, contact, address and KYC details.
- **loan_application:** Stores loan requests, product and branch information, financial details, eligibility results, workflow status and review information.
- **disbursement:** Stores the disbursed amount, date and unique disbursement reference.
- **application_history:** Maintains a history of application actions and status changes.
- **system_alert:** Stores overdue-review alerts.
- **utility_run:** Records scheduled and manual utility executions.
- **NG_CORE_BANKING:** Stores customer and loan details transferred to the simulated Core Banking system.

Primary keys, foreign keys, unique constraints and other database constraints help maintain data integrity. The disbursement table enforces at most one disbursement per application. The alert table prevents duplicate alerts of the same type for an application.

### 9. Transaction Management

Important multi-step operations, including loan submission, review, disbursement and Core Banking processing, are designed to use database transactions.

Transactions group related database changes so that they can be committed together or rolled back if an operation fails. This helps prevent partially completed workflow changes and inconsistent records.

### 10. Automated Utilities

#### Pending Review Utility

- Checks applications in `UNDER_REVIEW` status.
- Identifies applications overdue by more than two calendar days.
- Creates a persistent overdue alert per application and alert type.
- Generates a CSV report containing pending-review information.
- Supports scheduled and manual execution.
- Records utility execution information in the database.

#### Core Data Push Utility

- Checks for applications with `DISBURSED` status.
- Transfers application and customer details into `NG_CORE_BANKING`.
- Updates the application status to `CORE_BANKING_PUSH` and then `EXIT`.
- Uses database constraints and transactional processing to help maintain consistency and prevent duplicate records.

### 11. Reports

The Java application menu provides eight report options:

1. Application Register
2. Product Pipeline
3. Date-wise Disbursement
4. Branch-wise Disbursement
5. Overdue Reviews
6. Customers Without Disbursement
7. Repeat Applicants
8. Branch-wise Product Pipeline

The `sql/reports.sql` file also contains monthly and quarterly disbursement queries, including branch-wise variants. These additional queries are available as standalone SQL and are not currently connected to the Java report menu.

### 12. Exception Handling and Data Integrity

The application uses exception handling to manage invalid inputs, database errors and unsuccessful operations. Prepared statements are used for database queries, while unique constraints, foreign keys and transactions help prevent duplicate and inconsistent records.

### 13. Conclusion

The Mini Loan Origination Application demonstrates the use of Java, JDBC, MySQL, object-oriented programming, financial calculations, database transactions, scheduled utilities and SQL reporting in a practical loan-processing workflow. Its layered structure separates responsibilities and supports further development, such as integrating the additional SQL reports into the application menu.
