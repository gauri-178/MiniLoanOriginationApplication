
package com.newgen.loan.console;

import com.newgen.loan.model.Customer;
import com.newgen.loan.service.CustomerService;

import java.time.LocalDate;
import java.util.Scanner;

public class CustomerConsole {

    public static void run(Scanner scanner) {

        CustomerService customerService = new CustomerService();

        System.out.println("\n===== CUSTOMER REGISTRATION =====");

        try {

            System.out.print("Enter customer name: ");
            String name = scanner.nextLine();

            System.out.print("Enter date of birth (YYYY-MM-DD): ");
            LocalDate dob = LocalDate.parse(scanner.nextLine());

            System.out.print("Enter 10-digit mobile number: ");
            String mobile = scanner.nextLine();

            System.out.print("Enter address: ");
            String address = scanner.nextLine();

            System.out.print("Enter KYC details: ");
            String kycDetails = scanner.nextLine();

            Customer customer = new Customer(
                    name, dob, mobile, address, kycDetails
            );

            customerService.registerCustomer(customer);

        } catch (Exception e) {

            System.out.println(
                    "Customer registration failed: " + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
