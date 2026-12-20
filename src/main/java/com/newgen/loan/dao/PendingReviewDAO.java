
package com.newgen.loan.dao;

import com.newgen.loan.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PendingReviewDAO {

    public List<String[]> getPendingReviews(LocalDate businessDate)
            throws SQLException {

        List<String[]> pendingReviews = new ArrayList<>();

        String sql =
                "SELECT la.application_number, "
                + "c.name, "
                + "la.product, "
                + "la.requested_amount, "
                + "la.proposed_emi, "
                + "la.status, "
                + "la.submitted_at, "
                + "DATEDIFF(?, DATE(la.submitted_at)) AS days_waiting, "
                + "CASE "
                + "WHEN DATEDIFF(?, DATE(la.submitted_at)) > 2 "
                + "THEN 'Yes' ELSE 'No' "
                + "END AS overdue_flag "
                + "FROM loan_application la "
                + "JOIN customer c "
                + "ON la.customer_id = c.customer_id "
                + "WHERE la.status = 'UNDER_REVIEW' "
                + "ORDER BY la.submitted_at";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(
                    1, java.sql.Date.valueOf(businessDate));

            statement.setDate(
                    2, java.sql.Date.valueOf(businessDate));

            try (ResultSet rs = statement.executeQuery()) {

                while (rs.next()) {

                    String[] record = {
                            rs.getString("application_number"),
                            rs.getString("name"),
                            rs.getString("product"),
                            rs.getString("requested_amount"),
                            rs.getString("proposed_emi"),
                            rs.getString("status"),
                            rs.getString("submitted_at"),
                            String.valueOf(rs.getInt("days_waiting")),
                            rs.getString("overdue_flag")
                    };

                    pendingReviews.add(record);
                }
            }
        }

        return pendingReviews;
    }
}
