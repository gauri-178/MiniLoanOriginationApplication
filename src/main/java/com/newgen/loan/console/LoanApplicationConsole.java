
package com.newgen.loan.console;

import com.newgen.loan.model.LoanApplication;
import com.newgen.loan.service.LoanApplicationService;

import java.math.BigDecimal;
import java.util.Scanner;

public class LoanApplicationConsole {

    public static void run(Scanner scanner) {

        LoanApplicationService loanService =
                new LoanApplicationService();

        System.out.println("\n===== LOAN APPLICATION =====");

        try {

            LoanApplication application = new LoanApplication();

            System.out.print("Enter Customer ID: ");
            application.setCustomerId(
                    Integer.parseInt(scanner.nextLine()));

            System.out.println("\nSelect Loan Product:");
            System.out.println("1. PERSONAL");
            System.out.println("2. EDUCATION");
            System.out.print("Enter choice: ");

            String choice = scanner.nextLine().trim();

            if (choice.equals("1")) {
                application.setProduct("PERSONAL");
            } else if (choice.equals("2")) {
                application.setProduct("EDUCATION");
            } else {
                System.out.println("Invalid product choice.");
                return;
            }

            System.out.print("Enter Branch Code: ");
            application.setBranchCode(scanner.nextLine());

            System.out.print("Enter Branch Name: ");
            application.setBranchName(scanner.nextLine());

            System.out.print("Enter Requested Loan Amount (INR): ");
            application.setRequestedAmount(
                    new BigDecimal(scanner.nextLine()));

            System.out.print("Enter Tenure (months): ");
            application.setTenureMonths(
                    Integer.parseInt(scanner.nextLine()));

            System.out.print("Enter Monthly Net Income (INR): ");
            application.setMonthlyIncome(
                    new BigDecimal(scanner.nextLine()));

            System.out.print("Enter Existing Monthly Obligations (INR): ");
            application.setExistingMonthlyObligations(
                    new BigDecimal(scanner.nextLine()));

            // Create draft application
            boolean created = loanService.createDraft(application);

            if (!created) {
                System.out.println(
                        "Could not create loan application.");
                return;
            }

            System.out.println("\nDraft created successfully!");
            System.out.println(
                    "Application Number: "
                            + application.getApplicationNumber());

            System.out.print(
                    "\nDo you want to submit this application now? (Y/N): ");

            String submitChoice = scanner.nextLine();

            if (submitChoice.equalsIgnoreCase("Y")) {

                System.out.print("Enter Reviewer/Operator Code: ");
                String performedBy = scanner.nextLine();

                loanService.submitApplication(
                        application, performedBy);

            } else {
                System.out.println("Application saved as DRAFT.");
            }

        } catch (NumberFormatException e) {

            System.out.println(
                    "Invalid number entered. Please try again.");

        } catch (Exception e) {

            System.out.println(
                    "Loan application error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
