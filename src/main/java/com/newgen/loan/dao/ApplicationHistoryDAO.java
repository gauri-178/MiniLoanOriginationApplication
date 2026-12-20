
package com.newgen.loan.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ApplicationHistoryDAO {

    public boolean saveHistory(
            Connection connection,
            int applicationId,
            String action,
            String oldStatus,
            String newStatus,
            String performedBy,
            String remarks) {

        String sql = "INSERT INTO application_history "
                + "(application_id, action, old_status, new_status, "
                + "performed_by, performed_at, remarks) "
                + "VALUES (?, ?, ?, ?, ?, CURRENT_TIMESTAMP, ?)";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, applicationId);
            statement.setString(2, action);
            statement.setString(3, oldStatus);
            statement.setString(4, newStatus);
            statement.setString(5, performedBy);
            statement.setString(6, remarks);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println(
                    "Error saving application history: " + e.getMessage());
            return false;
        }
    }
}
