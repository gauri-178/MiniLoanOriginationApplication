
package com.newgen.loan.dao;

import com.newgen.loan.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class CoreBankingDAO {

    public List<String[]> getAllRecords() {

        List<String[]> records = new ArrayList<>();

        String sql = "SELECT application_id, customer_id, "
                + "customer_name, address, dob, kyc_details, "
                + "approved_amount, disbursed_amount, disbursed_date "
                + "FROM ng_core_banking ORDER BY disbursed_date DESC";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {

                String[] record = {
                    String.valueOf(rs.getInt("application_id")),
                    String.valueOf(rs.getInt("customer_id")),
                    rs.getString("customer_name"),
                    rs.getString("address"),
                    String.valueOf(rs.getDate("dob")),
                    rs.getString("kyc_details"),
                    String.valueOf(rs.getBigDecimal("approved_amount")),
                    String.valueOf(rs.getBigDecimal("disbursed_amount")),
                    String.valueOf(rs.getTimestamp("disbursed_date"))
                };

                records.add(record);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return records;
    }
}
