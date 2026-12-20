
package com.newgen.loan.console;

import com.newgen.loan.service.LoanApplicationService;
import com.newgen.loan.utility.PendingReviewScheduler;

import java.util.Scanner;

public class UtilityConsole {

    public static void run(Scanner scanner) {

        LoanApplicationService loanService =
                new LoanApplicationService();

        PendingReviewScheduler scheduler =
                new PendingReviewScheduler(loanService);

        System.out.println(
                "\n===== LOAN APPLICATION UTILITY =====");

        scheduler.start();

        try {

            while (true) {

                System.out.println("\n===== UTILITY MENU =====");
                System.out.println("1. Run Utility Now");
                System.out.println("2. Stop Scheduler and Return");

                System.out.print("Enter your choice: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {

                    case "1":

                        System.out.println(
                                "\nRunning pending review utility...");

                        boolean success =
                                loanService.executeOverdueAlertUtility();

                        if (success) {
                            System.out.println(
                                    "Utility executed successfully!");
                        } else {
                            System.out.println(
                                    "Utility execution failed.");
                        }

                        break;

                    case "2":

                        System.out.println(
                                "Returning to main menu...");
                        return;

                    default:
                        System.out.println(
                                "Invalid choice. Please try again.");
                }
            }

        } finally {

            scheduler.stop();

            System.out.println(
                    "Pending Review Utility stopped.");
        }
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
