
package com.newgen.loan.console;

import com.newgen.loan.dao.CustomerDAO;
import com.newgen.loan.model.Customer;

import java.util.List;
import java.util.Scanner;

public class CustomerSearchConsole {

    public static void run(Scanner scanner) {

        CustomerDAO customerDAO = new CustomerDAO();

        System.out.println("\n===== CUSTOMER SEARCH =====");
        System.out.println("1. Search by Customer ID");
        System.out.println("2. Search by Name");
        System.out.println("3. Search by Mobile Number");

        System.out.print("Enter your choice: ");

        String choice = scanner.nextLine().trim();

        switch (choice) {

            case "1":
                System.out.print("Enter Customer ID: ");
                int id = Integer.parseInt(scanner.nextLine());

                Customer customer = customerDAO.findById(id);

                if (customer != null) {
                    displayCustomer(customer);
                } else {
                    System.out.println("Customer not found.");
                }
                break;

            case "2":
                System.out.print("Enter Customer Name: ");
                String name = scanner.nextLine();

                List<Customer> customers =
                        customerDAO.findByName(name);

                if (customers.isEmpty()) {
                    System.out.println("No customers found.");
                } else {
                    for (Customer c : customers) {
                        displayCustomer(c);
                    }
                }
                break;

            case "3":
                System.out.print("Enter Mobile Number: ");
                String mobile = scanner.nextLine();

                Customer found = customerDAO.findByMobile(mobile);

                if (found != null) {
                    displayCustomer(found);
                } else {
                    System.out.println("Customer not found.");
                }
                break;

            default:
                System.out.println("Invalid choice.");
        }
    }

    private static void displayCustomer(Customer customer) {

        System.out.println("\nCustomer ID: " + customer.getCustomerId());
        System.out.println("Name: " + customer.getName());
        System.out.println("Date of Birth: " + customer.getDateOfBirth());
        System.out.println("Mobile: " + customer.getMobile());
        System.out.println("Address: " + customer.getAddress());
        System.out.println("KYC Details: " + customer.getKycDetails());
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
