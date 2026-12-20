# Mini Loan Origination Application

A Java-based loan origination system developed using Java 17, JDBC and MySQL as part of the Newgen Java and SQL Campus Assignment.

## Project Overview

The application manages the loan lifecycle, starting from customer registration and loan application creation to eligibility assessment, approval, disbursement and Core Banking integration.

It supports PERSONAL and EDUCATION loan products and provides automated financial calculations, scheduled utilities and SQL-based reports.

## Features

- Customer registration and search
- Loan application creation and submission
- Automated EMI and FOIR calculations
- Loan eligibility assessment
- Reviewer approval and rejection
- Simulated loan disbursement
- Application history and audit tracking
- Automatic Core Banking data push
- Overdue review alerts
- Scheduled pending review CSV generation
- Manual utility execution
- Twelve report options in the Java application menu, including monthly and quarterly disbursement summaries and branch-wise breakdowns

## Technology Stack

- Java 17
- MySQL
- JDBC
- Maven
- JUnit
- Visual Studio Code
- MySQL Workbench

## Project Structure

```text
MiniLoanOriginationApplication/
│
├── src/
│   ├── main/
│   │   └── java/
│   │       └── com/newgen/loan/
│   │           ├── config/
│   │           ├── console/
│   │           ├── dao/
│   │           ├── model/
│   │           ├── service/
│   │           ├── utility/
│   │           └── App.java
│   │
│   └── test/
│       └── java/
│           └── com/newgen/loan/
│               └── AppTest.java
│
├── documentation/
│   ├── Design_Document.md
│   ├── ER_Diagram.md
│   └── Test_Cases.md
│
├── sql/
│   ├── schema.sql
│   └── reports.sql
│
├── reports/
├── pom.xml
└── README.md
```

## Prerequisites

Before running the application, ensure that the following are installed:

- Java Development Kit (JDK) 17 or later
- Apache Maven
- MySQL Server
- MySQL Workbench (recommended)

## Database Setup

1. Start MySQL Server and open MySQL Workbench.
2. Open the project's `sql/schema.sql` file in MySQL Workbench.
3. Execute the complete `schema.sql` script. It creates the `loan_origination_db` database and the seven application tables.
4. Configure the database URL and username in `src/main/java/com/newgen/loan/config/DBConnection.java` if your local MySQL setup differs.
5. Set the MySQL password in the `DB_PASSWORD` environment variable. On Windows PowerShell, for the current terminal session, run:

   ```powershell
   $env:DB_PASSWORD = "your-local-mysql-password"
   ```

   Open a new terminal after setting a persistent environment variable with Windows Settings. Never put the actual password in source code or commit it to Git.
6. Ensure that MySQL Server is running before starting the application.

### SQL Reports

The `sql/reports.sql` file contains standalone SQL queries for application, product pipeline, overdue review, repeat applicant and daily, monthly and quarterly disbursement reports. The Java report menu includes monthly and quarterly summaries and branch-wise breakdowns.

The disbursement queries use date-range parameters. Queries containing `?` placeholders are intended for parameterised execution through JDBC; replace the placeholders with suitable values if testing manually in MySQL Workbench.

## Running the Application

Open a terminal in the project root directory.

### Compile and run tests

```bash
mvn clean test
```

### Run the application

```bash
mvn exec:java "-Dexec.mainClass=com.newgen.loan.App"
```

## Main Menu

The application provides the following options:

1. Customer Registration
2. Customer Search
3. Create Loan Application
4. Loan Application Review
5. Loan Disbursement
6. Manual Core Banking Integration
7. Automatic Core Data Push Utility
8. Overdue Alert Generation
9. Pending Review Utility
10. Loan Reports
0. Exit

## Testing Results

The recorded Maven test execution completed successfully:

- Tests run: 7
- Failures: 0
- Errors: 0
- Skipped: 0
- Build status: BUILD SUCCESS

The automatic Core Banking workflow was also exercised and verified through MySQL records and application history.

These automated unit-test results are separate from the manual functional and integration scenarios documented in `documentation/Test_Cases.md`.

## Documentation

Additional project documentation is available in the `documentation` folder:

- `Design_Document.md` — software architecture, modules and workflow
- `ER_Diagram.md` — database entities and relationships
- `Test_Cases.md` — functional, unit and integration test scenarios

## Author

Developed as an individual Java and SQL campus assignment for Newgen Software.
