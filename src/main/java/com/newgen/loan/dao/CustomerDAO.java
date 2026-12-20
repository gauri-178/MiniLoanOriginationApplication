
package com.newgen.loan.dao;

import java.util.ArrayList;
import java.util.List;
import com.newgen.loan.config.DBConnection;
import com.newgen.loan.model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CustomerDAO {

    public boolean addCustomer(Customer customer) {

        String sql = "INSERT INTO customer "
                + "(name, date_of_birth, mobile, address, kyc_details) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, customer.getName());
            statement.setDate(2,
                    java.sql.Date.valueOf(customer.getDateOfBirth()));
            statement.setString(3, customer.getMobile());
            statement.setString(4, customer.getAddress());
            statement.setString(5, customer.getKycDetails());

            int rowsInserted = statement.executeUpdate();

            if (rowsInserted > 0) {
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        customer.setCustomerId(keys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.out.println("Error adding customer: " + e.getMessage());
        }

        return false;
    }

public Customer findById(int customerId) {

    String sql = "SELECT * FROM customer WHERE customer_id = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setInt(1, customerId);

        try (ResultSet rs = statement.executeQuery()) {
            if (rs.next()) {
                return mapCustomer(rs);
            }
        }

    } catch (SQLException e) {
        System.out.println("Error searching customer: " + e.getMessage());
    }

    return null;
}


public List<Customer> findByName(String name) {

    List<Customer> customers = new ArrayList<>();

    String sql = "SELECT * FROM customer WHERE name LIKE ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, "%" + name + "%");

        try (ResultSet rs = statement.executeQuery()) {
            while (rs.next()) {
                customers.add(mapCustomer(rs));
            }
        }

    } catch (SQLException e) {
        System.out.println("Error searching customer: " + e.getMessage());
    }

    return customers;
}

public Customer findByMobile(String mobile) {

    String sql = "SELECT * FROM customer WHERE mobile = ?";

    try (Connection connection = DBConnection.getConnection();
         PreparedStatement statement = connection.prepareStatement(sql)) {

        statement.setString(1, mobile);

        try (ResultSet rs = statement.executeQuery()) {
            if (rs.next()) {
                return mapCustomer(rs);
            }
        }

    } catch (SQLException e) {
        System.out.println("Error searching customer: " + e.getMessage());
    }

    return null;
}


private Customer mapCustomer(ResultSet rs) throws SQLException {

    Customer customer = new Customer();

    customer.setCustomerId(rs.getInt("customer_id"));
    customer.setName(rs.getString("name"));
    customer.setDateOfBirth(
            rs.getDate("date_of_birth").toLocalDate());
    customer.setMobile(rs.getString("mobile"));
    customer.setAddress(rs.getString("address"));
    customer.setKycDetails(rs.getString("kyc_details"));

    return customer;
    }
}
