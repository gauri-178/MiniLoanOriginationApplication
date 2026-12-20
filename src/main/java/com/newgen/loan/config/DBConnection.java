
package com.newgen.loan.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

import com.mysql.cj.jdbc.AbandonedConnectionCleanupThread;

public class DBConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/loan_origination_db";

    private static final String USER = "root";

  
    private static final String PASSWORD = System.getenv("DB_PASSWORD");

    static {
        if (PASSWORD == null || PASSWORD.isBlank()) {
            throw new IllegalStateException(
                    "DB_PASSWORD environment variable is not set.");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void shutdown() {

    try {
        AbandonedConnectionCleanupThread.checkedShutdown();

        System.out.println(
                "MySQL cleanup thread stopped successfully.");

    } catch (Exception e) {

        System.out.println(
                "Could not stop MySQL cleanup thread: "
                        + e.getMessage());
    }
}

    public static void main(String[] args) {

        try (Connection connection = getConnection()) {

            System.out.println(
                    "Database connected successfully!");

        } catch (SQLException e) {

            System.out.println(
                    "Database connection failed!");

            e.printStackTrace();

        } finally {
            shutdown();
        }
    }
}
