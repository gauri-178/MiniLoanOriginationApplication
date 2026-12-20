
package com.newgen.loan.dao;

import com.newgen.loan.config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;

public class UtilityRunDAO {

    
    public int startRun() {

        String sql =
                "INSERT INTO utility_run "
                + "(started_at, result, applications_processed, "
                + "alerts_created) "
                + "VALUES (CURRENT_TIMESTAMP, 'RUNNING', 0, 0)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(
                             sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }

        } catch (SQLException e) {
            System.out.println(
                    "Error starting utility run: " + e.getMessage());
        }

        return -1;
    }

    
    public boolean finishRun(
            int runId,
            String result,
            int applicationsProcessed,
            int alertsCreated,
            String errorMessage) {

        String sql =
                "UPDATE utility_run SET "
                + "completed_at = CURRENT_TIMESTAMP, "
                + "result = ?, "
                + "applications_processed = ?, "
                + "alerts_created = ?, "
                + "error_message = ? "
                + "WHERE run_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, result);
            statement.setInt(2, applicationsProcessed);
            statement.setInt(3, alertsCreated);

            if (errorMessage == null) {
                statement.setNull(4, Types.VARCHAR);
            } else {
                statement.setString(4, errorMessage);
            }

            statement.setInt(5, runId);

            return statement.executeUpdate() == 1;

        } catch (SQLException e) {
            System.out.println(
                    "Error finishing utility run: " + e.getMessage());
            return false;
        }
    }
}
