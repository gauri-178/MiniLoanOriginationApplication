package com.newgen.loan.dao;

import java.util.LinkedHashMap;
import java.util.Map;
import com.newgen.loan.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportDAO {

    public void applicationRegister(
            String product, String status) {

        String sql =
                "SELECT la.application_number, c.name AS customer_name, "
                + "la.product, la.requested_amount, la.proposed_emi, "
                + "la.status, la.submitted_at "
                + "FROM loan_application la "
                + "JOIN customer c ON la.customer_id = c.customer_id "
                + "WHERE (? IS NULL OR la.product = ?) "
                + "AND (? IS NULL OR la.status = ?) "
                + "ORDER BY la.created_at DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, product);
            statement.setString(2, product);
            statement.setString(3, status);
            statement.setString(4, status);

            try (ResultSet rs = statement.executeQuery()) {

                System.out.println("\n===== APPLICATION REGISTER =====");

                while (rs.next()) {
                    System.out.println(
                            rs.getString("application_number") + " | "
                            + rs.getString("customer_name") + " | "
                            + rs.getString("product") + " | "
                            + rs.getBigDecimal("requested_amount") + " | "
                            + rs.getBigDecimal("proposed_emi") + " | "
                            + rs.getString("status") + " | "
                            + rs.getTimestamp("submitted_at"));
                }
            }

        } catch (SQLException e) {
            System.out.println("Report error: " + e.getMessage());
        }
    }
    
public void productPipeline() {

    String sql =
            "SELECT product, status, "
            + "COUNT(*) AS application_count, "
            + "SUM(requested_amount) AS total_requested_amount "
            + "FROM loan_application "
            + "GROUP BY product, status "
            + "ORDER BY product, status";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet rs = statement.executeQuery()) {

        System.out.println("\n===== PRODUCT PIPELINE =====");

        while (rs.next()) {
            System.out.println(
                    rs.getString("product") + " | "
                    + rs.getString("status") + " | "
                    + rs.getInt("application_count") + " | "
                    + rs.getBigDecimal("total_requested_amount"));
        }

    } catch (SQLException e) {
        System.out.println("Report error: " + e.getMessage());
    }
}

public void dateWiseDisbursement(
        String startDate, String endDate) {

    String sql =
            "SELECT DATE(disbursed_at) AS disbursement_date, "
            + "COUNT(*) AS disbursement_count, "
            + "SUM(amount) AS total_disbursed_amount "
            + "FROM disbursement "
            + "WHERE DATE(disbursed_at) BETWEEN ? AND ? "
            + "GROUP BY DATE(disbursed_at) "
            + "ORDER BY disbursement_date";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setDate(1, java.sql.Date.valueOf(startDate));
        statement.setDate(2, java.sql.Date.valueOf(endDate));

        try (ResultSet rs = statement.executeQuery()) {

            System.out.println("\n===== DATE-WISE DISBURSEMENT =====");

            while (rs.next()) {
                System.out.println(
                        rs.getDate("disbursement_date") + " | "
                        + rs.getInt("disbursement_count") + " | "
                        + rs.getBigDecimal("total_disbursed_amount"));
            }
        }

    } catch (SQLException e) {
        System.out.println("Report error: " + e.getMessage());
    }
}

public void branchWiseDisbursement(
        String startDate, String endDate) {

    String sql =
            "SELECT la.branch_code, la.branch_name, "
            + "COUNT(d.disbursement_id) AS disbursement_count, "
            + "SUM(d.amount) AS total_disbursed_amount "
            + "FROM disbursement d "
            + "JOIN loan_application la "
            + "ON d.application_id = la.application_id "
            + "WHERE DATE(d.disbursed_at) BETWEEN ? AND ? "
            + "GROUP BY la.branch_code, la.branch_name "
            + "ORDER BY la.branch_code";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setDate(1, java.sql.Date.valueOf(startDate));
        statement.setDate(2, java.sql.Date.valueOf(endDate));

        try (ResultSet rs = statement.executeQuery()) {

            System.out.println("\n===== BRANCH-WISE DISBURSEMENT =====");

            while (rs.next()) {
                System.out.println(
                        rs.getString("branch_code") + " | "
                        + rs.getString("branch_name") + " | "
                        + rs.getInt("disbursement_count") + " | "
                        + rs.getBigDecimal("total_disbursed_amount"));
            }
        }

    } catch (SQLException e) {
        System.out.println("Report error: " + e.getMessage());
    }
}

public void overdueReviews() {

    String sql =
            "SELECT la.application_number, "
            + "c.name AS customer_name, "
            + "la.requested_amount, "
            + "DATEDIFF(CURDATE(), DATE(la.submitted_at)) AS days_waiting "
            + "FROM loan_application la "
            + "JOIN customer c ON la.customer_id = c.customer_id "
            + "WHERE la.status = 'UNDER_REVIEW' "
            + "AND DATEDIFF(CURDATE(), DATE(la.submitted_at)) > 2 "
            + "ORDER BY days_waiting DESC";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet rs = statement.executeQuery()) {

        System.out.println("\n===== OVERDUE REVIEWS =====");

        while (rs.next()) {
            System.out.println(
                    rs.getString("application_number") + " | "
                    + rs.getString("customer_name") + " | "
                    + rs.getBigDecimal("requested_amount") + " | "
                    + rs.getInt("days_waiting") + " days");
        }

    } catch (SQLException e) {
        System.out.println("Report error: " + e.getMessage());
    }
}

public void customersWithoutDisbursement() {

    String sql =
            "SELECT c.customer_id, c.name AS customer_name, c.mobile "
            + "FROM customer c "
            + "WHERE EXISTS ( "
            + "SELECT 1 FROM loan_application la "
            + "WHERE la.customer_id = c.customer_id) "
            + "AND NOT EXISTS ( "
            + "SELECT 1 FROM loan_application la "
            + "JOIN disbursement d "
            + "ON la.application_id = d.application_id "
            + "WHERE la.customer_id = c.customer_id)";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet rs = statement.executeQuery()) {

        System.out.println("\n===== CUSTOMERS WITHOUT DISBURSEMENT =====");

        while (rs.next()) {
            System.out.println(
                    rs.getInt("customer_id") + " | "
                    + rs.getString("customer_name") + " | "
                    + rs.getString("mobile"));
        }

    } catch (SQLException e) {
        System.out.println("Report error: " + e.getMessage());
    }
}

public void repeatApplicants() {

    String sql =
            "SELECT c.customer_id, "
            + "c.name AS customer_name, "
            + "COUNT(la.application_id) AS application_count, "
            + "SUM(la.requested_amount) AS total_requested_amount "
            + "FROM customer c "
            + "JOIN loan_application la "
            + "ON c.customer_id = la.customer_id "
            + "GROUP BY c.customer_id, c.name "
            + "HAVING COUNT(la.application_id) > 1 "
            + "ORDER BY application_count DESC";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet rs = statement.executeQuery()) {

        System.out.println("\n===== REPEAT APPLICANTS =====");

        while (rs.next()) {
            System.out.println(
                    rs.getInt("customer_id") + " | "
                    + rs.getString("customer_name") + " | "
                    + rs.getInt("application_count") + " | "
                    + rs.getBigDecimal("total_requested_amount"));
        }

    } catch (SQLException e) {
        System.out.println("Report error: " + e.getMessage());
    }
}


public void branchWiseProductPipeline() {

    String sql =
            "SELECT branch_code, branch_name, product, "
            + "COUNT(*) AS application_count, "
            + "SUM(requested_amount) AS total_requested_amount "
            + "FROM loan_application "
            + "GROUP BY branch_code, branch_name, product "
            + "ORDER BY branch_code, product";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet rs = statement.executeQuery()) {

        System.out.println("\n===== BRANCH-WISE PRODUCT PIPELINE =====");

        while (rs.next()) {
            System.out.println(
                    rs.getString("branch_code") + " | "
                    + rs.getString("branch_name") + " | "
                    + rs.getString("product") + " | "
                    + rs.getInt("application_count") + " | "
                    + rs.getBigDecimal("total_requested_amount"));
        }

    } catch (SQLException e) {
        System.out.println("Report error: " + e.getMessage());
    }
}

public void monthlyDisbursement(String startDate, String endDate) {
    periodDisbursement(startDate, endDate, false, false);
}


public void monthlyBranchWiseDisbursement(String startDate, String endDate) {
    periodDisbursement(startDate, endDate, true, false);
}


public void quarterlyDisbursement(String startDate, String endDate) {
    periodDisbursement(startDate, endDate, false, true);
}


public void quarterlyBranchWiseDisbursement(String startDate, String endDate) {
    periodDisbursement(startDate, endDate, true, true);
}

private void periodDisbursement(
        String startDate, String endDate, boolean byBranch, boolean quarterly) {

    String periodExpression = quarterly
            ? "QUARTER(d.disbursed_at)" : "MONTH(d.disbursed_at)";
    StringBuilder sql = new StringBuilder(
            "SELECT YEAR(d.disbursed_at) AS disbursement_year, ")
            .append(periodExpression).append(" AS disbursement_period, ")
            .append("COUNT(d.disbursement_id) AS disbursement_count, ")
            .append("SUM(d.amount) AS total_disbursed_amount ");
    if (byBranch) {
        sql.insert(sql.indexOf("COUNT("),
                "la.branch_code, la.branch_name, ");
    }
    sql.append("FROM disbursement d ");
    if (byBranch) {
        sql.append("JOIN loan_application la ON d.application_id = la.application_id ");
    }
    sql.append("WHERE DATE(d.disbursed_at) BETWEEN ? AND ? ")
       .append("GROUP BY YEAR(d.disbursed_at), ").append(periodExpression);
    if (byBranch) {
        sql.append(", la.branch_code, la.branch_name ");
    }
    sql.append(" ORDER BY disbursement_year, disbursement_period");
    if (byBranch) {
        sql.append(", la.branch_code");
    }

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql.toString())) {
        statement.setDate(1, java.sql.Date.valueOf(startDate));
        statement.setDate(2, java.sql.Date.valueOf(endDate));
        try (ResultSet rs = statement.executeQuery()) {
            System.out.println("\n===== " + (quarterly ? "QUARTERLY" : "MONTHLY")
                    + (byBranch ? " BRANCH-WISE" : "") + " DISBURSEMENT =====");
            while (rs.next()) {
                String row = rs.getInt("disbursement_year") + " | "
                        + rs.getInt("disbursement_period") + " | ";
                if (byBranch) {
                    row += rs.getString("branch_code") + " | "
                            + rs.getString("branch_name") + " | ";
                }
                row += rs.getInt("disbursement_count") + " | "
                        + rs.getBigDecimal("total_disbursed_amount");
                System.out.println(row);
            }
        }
    } catch (SQLException e) {
        System.out.println("Report error: " + e.getMessage());
    } catch (IllegalArgumentException e) {
        System.out.println("Invalid date. Use YYYY-MM-DD.");
    }
}

public Map<String, Object> getReportSummary() {

    Map<String, Object> report = new LinkedHashMap<>();

    String sql =
            "SELECT "
            + "(SELECT COUNT(*) FROM customer) AS total_customers, "
            + "(SELECT COUNT(*) FROM loan_application) AS total_applications, "
            + "(SELECT COUNT(*) FROM loan_application WHERE status = 'APPROVED') AS approved_loans, "
            + "(SELECT COUNT(*) FROM loan_application WHERE status = 'REJECTED') AS rejected_loans, "
            + "(SELECT COUNT(*) FROM loan_application WHERE status = 'DISBURSED') AS disbursed_loans, "
            + "(SELECT COALESCE(SUM(disbursed_amount), 0) FROM ng_core_banking) AS total_disbursed_amount";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql);
         ResultSet rs = statement.executeQuery()) {

        if (rs.next()) {
            report.put("totalCustomers", rs.getInt("total_customers"));
            report.put("totalApplications", rs.getInt("total_applications"));
            report.put("approvedLoans", rs.getInt("approved_loans"));
            report.put("rejectedLoans", rs.getInt("rejected_loans"));
            report.put("disbursedLoans", rs.getInt("disbursed_loans"));
            report.put("totalDisbursedAmount",
                    rs.getBigDecimal("total_disbursed_amount"));
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return report;
}

}
