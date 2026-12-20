# Entity Relationship Diagram (ERD)

The following ER diagram represents the seven database tables used in the Mini Loan Origination Application and their relationships.

```mermaid
erDiagram
    CUSTOMER ||--o{ LOAN_APPLICATION : submits
    LOAN_APPLICATION ||--o| DISBURSEMENT : has
    LOAN_APPLICATION ||--o{ APPLICATION_HISTORY : records
    LOAN_APPLICATION ||--o{ SYSTEM_ALERT : generates
    LOAN_APPLICATION ||--o| NG_CORE_BANKING : transfers

    CUSTOMER {
        int customer_id PK
        varchar name
        date date_of_birth
        varchar(10) mobile UK
        varchar address
        varchar kyc_details
    }

    LOAN_APPLICATION {
        int application_id PK
        varchar application_number UK
        int customer_id FK
        varchar product
        varchar branch_code
        varchar branch_name
        decimal requested_amount
        int tenure_months
        decimal monthly_income
        decimal existing_monthly_obligations
        decimal annual_interest_rate
        decimal proposed_emi
        decimal foir_percentage
        boolean eligible
        varchar eligibility_reasons
        varchar status
        datetime created_at
        datetime submitted_at
        datetime decided_at
        varchar reviewer_code
        varchar decision_reason
    }

    DISBURSEMENT {
        int disbursement_id PK
        int application_id FK_UK
        varchar reference UK
        decimal amount
        datetime disbursed_at
    }

    APPLICATION_HISTORY {
        int history_id PK
        int application_id FK
        varchar action
        varchar old_status
        varchar new_status
        varchar performed_by
        datetime performed_at
        varchar remarks
    }

    SYSTEM_ALERT {
        int alert_id PK
        int application_id FK
        varchar alert_type
        datetime created_at
    }

    UTILITY_RUN {
        int run_id PK
        datetime started_at
        datetime completed_at
        varchar result
        int applications_processed
        int alerts_created
        varchar error_message
    }

    NG_CORE_BANKING {
        int application_id PK_FK
        int customer_id FK
        varchar customer_name
        varchar address
        date dob
        varchar kyc_details
        decimal approved_amount
        decimal disbursed_amount
        datetime disbursed_date
    }
```

## Relationships

1. **CUSTOMER to LOAN_APPLICATION (1:M):** One customer can submit multiple loan applications. Each application belongs to one customer.
2. **LOAN_APPLICATION to DISBURSEMENT (1:0..1):** An application can have at most one disbursement. Each disbursement belongs to one application.
3. **LOAN_APPLICATION to APPLICATION_HISTORY (1:M):** One application can have multiple history records. Each history record belongs to one application.
4. **LOAN_APPLICATION to SYSTEM_ALERT (1:M):** One application can generate multiple alerts. Each alert belongs to one application.
5. **LOAN_APPLICATION to NG_CORE_BANKING (1:0..1):** An application can have at most one corresponding Core Banking record.

## Important Constraints

- `CUSTOMER.mobile` is unique.
- `LOAN_APPLICATION.application_number` is unique.
- `DISBURSEMENT.application_id` is unique, ensuring at most one disbursement per application.
- `DISBURSEMENT.reference` is unique.
- `SYSTEM_ALERT` has a composite unique constraint on `(application_id, alert_type)`, preventing duplicate alerts of the same type for one application.
- `NG_CORE_BANKING.application_id` is both the primary key and a foreign key referencing `LOAN_APPLICATION.application_id`.
- Foreign keys maintain referential integrity between related tables.
