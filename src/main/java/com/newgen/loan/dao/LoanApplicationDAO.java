
package com.newgen.loan.dao;

import com.newgen.loan.config.DBConnection;
import com.newgen.loan.model.LoanApplication;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;

public class LoanApplicationDAO {

    public boolean saveDraft(LoanApplication application) {

        String sql = "INSERT INTO loan_application "
                + "(application_number, customer_id, product, branch_code, "
                + "branch_name, requested_amount, tenure_months, "
                + "monthly_income, existing_monthly_obligations, "
                + "annual_interest_rate, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT')";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, application.getApplicationNumber());
            statement.setInt(2, application.getCustomerId());
            statement.setString(3, application.getProduct());
            statement.setString(4, application.getBranchCode());
            statement.setString(5, application.getBranchName());
            statement.setBigDecimal(6, application.getRequestedAmount());
            statement.setInt(7, application.getTenureMonths());
            statement.setBigDecimal(8, application.getMonthlyIncome());
            statement.setBigDecimal(9,
                    application.getExistingMonthlyObligations());
            statement.setBigDecimal(10,
                    application.getAnnualInterestRate());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted > 0) {

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        application.setApplicationId(keys.getInt(1));
                    }
                }

                System.out.println("Loan application saved successfully!");
                System.out.println(
                        "Application ID: " + application.getApplicationId());

                return true;
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error saving loan application: " + e.getMessage());
        }

        return false;
    }

    public boolean updateAssessment(
            Connection connection,
            LoanApplication application,
            String newStatus) {
        
        if (!"UNDER_REVIEW".equals(newStatus)&& !"REJECTED".equals(newStatus)) {
            throw new IllegalArgumentException("Invalid submission status.");
        }
        String sql = "UPDATE loan_application SET "
                + "annual_interest_rate = ?, "
                + "proposed_emi = ?, "
                + "foir_percentage = ?, "
                + "eligible = ?, "
                + "eligibility_reasons = ?, "
                + "status = ?, "
                + "submitted_at = CURRENT_TIMESTAMP "
                + "WHERE application_id = ? AND status = 'DRAFT'";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setBigDecimal(
                    1, application.getAnnualInterestRate());

            statement.setBigDecimal(
                    2, application.getProposedEmi());

            statement.setBigDecimal(
                    3, application.getFoirPercentage());

            statement.setBoolean(
                    4, Boolean.TRUE.equals(application.getEligible()));

            statement.setString(
                    5, application.getEligibilityReasons());

            statement.setString(6, newStatus);

            statement.setInt(
                    7, application.getApplicationId());

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println(
                    "Error updating loan assessment: " + e.getMessage());
            return false;
        }
    }

    public boolean hasActiveApplication(int customerId, String product)
            throws SQLException {

        String sql = "SELECT 1 FROM loan_application "
                + "WHERE customer_id = ? "
                + "AND product = ? "
                + "AND status IN ('DRAFT', 'UNDER_REVIEW', 'APPROVED') "
                + "LIMIT 1";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);
            statement.setString(2, product);

            try (ResultSet rs = statement.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean updateReviewDecision(
            Connection connection,
            int applicationId,
            String newStatus,
            String reviewerCode,
            String decisionReason) {

        if (!"APPROVED".equals(newStatus)
                && !"REJECTED".equals(newStatus)) {
            throw new IllegalArgumentException(
                    "Invalid review decision.");
        }

        String sql = "UPDATE loan_application SET "
                + "status = ?, "
                + "decided_at = CURRENT_TIMESTAMP, "
                + "reviewer_code = ?, "
                + "decision_reason = ? "
                + "WHERE application_id = ? "
                + "AND status = 'UNDER_REVIEW'";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, newStatus);
            statement.setString(2, reviewerCode);
            statement.setString(3, decisionReason);
            statement.setInt(4, applicationId);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println(
                    "Error updating review decision: "
                            + e.getMessage());
            return false;
        }
    }

    
public boolean disburseApprovedApplication(
        Connection connection,
        int applicationId,
        String reference) throws SQLException {

    String insertSql =
            "INSERT INTO disbursement "
            + "(application_id, reference, amount, disbursed_at) "
            + "SELECT application_id, ?, requested_amount, "
            + "CURRENT_TIMESTAMP "
            + "FROM loan_application "
            + "WHERE application_id = ? AND status = 'APPROVED'";

    try (PreparedStatement statement =
                 connection.prepareStatement(insertSql)) {

        statement.setString(1, reference);
        statement.setInt(2, applicationId);

        if (statement.executeUpdate() != 1) {
            return false;
        }
    }

    String coreBankingSql =
            "INSERT INTO ng_core_banking "
            + "(application_id, customer_id, customer_name, "
            + "address, dob, kyc_details, approved_amount, "
            + "disbursed_amount, disbursed_date) "
            + "SELECT la.application_id, c.customer_id, c.name, "
            + "c.address, c.date_of_birth, c.kyc_details, "
            + "la.requested_amount, la.requested_amount, "
            + "CURRENT_TIMESTAMP "
            + "FROM loan_application la "
            + "JOIN customer c ON la.customer_id = c.customer_id "
            + "WHERE la.application_id = ? "
            + "AND la.status = 'APPROVED'";

    try (PreparedStatement statement =
                 connection.prepareStatement(coreBankingSql)) {

        statement.setInt(1, applicationId);

        if (statement.executeUpdate() != 1) {
            return false;
        }
    }

    String updateSql =
            "UPDATE loan_application "
            + "SET status = 'DISBURSED' "
            + "WHERE application_id = ? AND status = 'APPROVED'";

    try (PreparedStatement statement =
                 connection.prepareStatement(updateSql)) {

        statement.setInt(1, applicationId);

        return statement.executeUpdate() == 1;
    }
}

    public boolean pushToCoreBanking(
            Connection connection,
            int applicationId) throws SQLException {

        String sql =
                "INSERT INTO NG_CORE_BANKING "
                + "(application_id, customer_id, customer_name, "
                + "address, dob, kyc_details, approved_amount, "
                + "disbursed_amount, disbursed_date) "
                + "SELECT la.application_id, c.customer_id, c.name, "
                + "c.address, c.date_of_birth, c.kyc_details, "
                + "la.requested_amount, d.amount, d.disbursed_at "
                + "FROM loan_application la "
                + "JOIN customer c ON la.customer_id = c.customer_id "
                + "JOIN disbursement d "
                + "ON la.application_id = d.application_id "
                + "WHERE la.application_id = ? "
                + "AND la.status = 'DISBURSED'";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, applicationId);

            return statement.executeUpdate() == 1;
        }
    }

    public boolean updateCoreBankingStatus(
            Connection connection,
            int applicationId) throws SQLException {

        String sql =
                "UPDATE loan_application "
                + "SET status = 'CORE_BANKING_PUSH' "
                + "WHERE application_id = ? "
                + "AND status = 'DISBURSED'";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, applicationId);

            return statement.executeUpdate() == 1;
        }
    }

    public int generateOverdueAlerts(
            Connection connection,
            LocalDate businessDate) throws SQLException {

        String sql =
                "INSERT IGNORE INTO system_alert "
                + "(application_id, alert_type) "
                + "SELECT application_id, 'REVIEW_OVERDUE' "
                + "FROM loan_application "
                + "WHERE status = 'UNDER_REVIEW' "
                + "AND submitted_at IS NOT NULL "
                + "AND DATEDIFF(?, DATE(submitted_at)) > 2";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(
                    1, java.sql.Date.valueOf(businessDate));

            return statement.executeUpdate();
        }
    }

public java.util.List<Integer> findPendingCoreBankingApplications()
        throws SQLException {

    java.util.List<Integer> applicationIds =
            new java.util.ArrayList<>();

    String sql =
            "SELECT application_id "
            + "FROM loan_application "
            + "WHERE status = 'DISBURSED' "
            + "ORDER BY application_id";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement =
                 connection.prepareStatement(sql);
         ResultSet rs = statement.executeQuery()) {

        while (rs.next()) {
            applicationIds.add(rs.getInt("application_id"));
        }
    }

    return applicationIds;
}

public boolean updateExitStatus(Connection connection, int applicationId)
        throws SQLException {

    String sql =
            "UPDATE loan_application "
            + "SET status = 'EXIT' "
            + "WHERE application_id = ? "
            + "AND status = 'CORE_BANKING_PUSH' "
            + "AND EXISTS ("
            + "SELECT 1 FROM NG_CORE_BANKING "
            + "WHERE NG_CORE_BANKING.application_id = loan_application.application_id"
            + ")";

    try (PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, applicationId);

        return statement.executeUpdate() == 1;
    }
}
}
