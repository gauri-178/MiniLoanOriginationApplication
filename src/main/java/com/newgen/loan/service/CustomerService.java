
package com.newgen.loan.service;

import com.newgen.loan.dao.CustomerDAO;
import com.newgen.loan.model.Customer;

import java.time.LocalDate;
import java.time.Period;

public class CustomerService {

    private final CustomerDAO customerDAO;

    public CustomerService() {
        this.customerDAO = new CustomerDAO();
    }

    
    public boolean registerCustomer(Customer customer) {

        
        if (customer.getName() == null ||
                customer.getName().trim().isEmpty()) {
            System.out.println("Customer name cannot be empty.");
            return false;
        }

        
        if (customer.getDateOfBirth() == null) {
            System.out.println("Date of birth is required.");
            return false;
        }

        LocalDate today = LocalDate.now();
        LocalDate dob = customer.getDateOfBirth();

        if (dob.isAfter(today)) {
            System.out.println("Date of birth cannot be in the future.");
            return false;
        }

        
        int age = Period.between(dob, today).getYears();

        if (age < 21 || age > 60) {
            System.out.println(
                    "Customer age must be between 21 and 60 years.");
            return false;
        }

        
        if (customer.getMobile() == null ||
                !customer.getMobile().matches("\\d{10}")) {
            System.out.println(
                    "Mobile number must contain exactly 10 digits.");
            return false;
        }

        
        if (customerDAO.findByMobile(customer.getMobile()) != null) {
            System.out.println("Mobile number already exists.");
            return false;
        }

        
        boolean result = customerDAO.addCustomer(customer);

        if (result) {
            System.out.println("Customer registered successfully!");
            System.out.println(
                    "Customer ID: " + customer.getCustomerId());
        }

        return result;
    }
}
