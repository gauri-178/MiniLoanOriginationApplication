
package com.newgen.loan.console;

import com.newgen.loan.service.LoanApplicationService;
import com.newgen.loan.utility.CoreDataPushScheduler;

import java.util.Scanner;

public class CoreDataPushConsole {

    public static void run(Scanner scanner) {

        LoanApplicationService loanService =
                new LoanApplicationService();

        CoreDataPushScheduler scheduler =
                new CoreDataPushScheduler(loanService);

        System.out.println("\n===== CORE DATA PUSH UTILITY =====");

        scheduler.start();

        try {

            while (true) {

                System.out.println("\n1. Run Utility Now");
                System.out.println("2. Stop Scheduler and Return");
                System.out.print("Enter your choice: ");

                String choice = scanner.nextLine().trim();

                switch (choice) {

                    case "1":
                        int processed =
                                loanService.executeCoreDataPush(
                                        "CORE_DATA_PUSH");

                        System.out.println(
                                "Applications processed: " + processed);
                        break;

                    case "2":
                        System.out.println(
                                "Returning to main menu...");
                        return;

                    default:
                        System.out.println("Invalid choice.");
                }
            }

        } finally {
            scheduler.stop();
        }
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
