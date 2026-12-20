
package com.newgen.loan.console;

import com.newgen.loan.service.LoanApplicationService;
import java.util.Scanner;

public class LoanReviewConsole {

    public static void run(Scanner scanner) {

        LoanApplicationService loanService =
                new LoanApplicationService();

        System.out.println("\n===== LOAN APPLICATION REVIEW =====");

        try {

            System.out.print("Enter Application ID: ");
            int applicationId =
                    Integer.parseInt(scanner.nextLine());

            System.out.println("\nSelect Review Decision:");
            System.out.println("1. APPROVE");
            System.out.println("2. REJECT");

            System.out.print("Enter choice: ");
            String choice = scanner.nextLine().trim();

            String newStatus;

            if (choice.equals("1")) {
                newStatus = "APPROVED";
            } else if (choice.equals("2")) {
                newStatus = "REJECTED";
            } else {
                System.out.println("Invalid choice.");
                return;
            }

            System.out.print("Enter Reviewer Code: ");
            String reviewerCode = scanner.nextLine();

            String decisionReason;

            if (newStatus.equals("REJECTED")) {

                System.out.print("Enter Rejection Reason: ");
                decisionReason = scanner.nextLine();

                if (decisionReason.trim().isEmpty()) {
                    System.out.println(
                            "Rejection reason cannot be empty.");
                    return;
                }

            } else {
                decisionReason = "Application approved.";
            }

            loanService.reviewApplication(
                    applicationId,
                    newStatus,
                    reviewerCode,
                    decisionReason
            );

        } catch (NumberFormatException e) {

            System.out.println("Invalid Application ID.");

        } catch (Exception e) {

            System.out.println(
                    "Review operation failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
