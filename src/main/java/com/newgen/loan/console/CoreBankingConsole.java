
package com.newgen.loan.console;

import com.newgen.loan.service.LoanApplicationService;
import java.util.Scanner;

public class CoreBankingConsole {

    public static void run(Scanner scanner) {

        LoanApplicationService loanService =
                new LoanApplicationService();

        System.out.println("\n===== CORE BANKING INTEGRATION =====");

        try {

            System.out.print("Enter Application ID: ");
            int applicationId =
                    Integer.parseInt(scanner.nextLine());

            System.out.print("Enter Operator Code: ");
            String performedBy = scanner.nextLine();

            System.out.print(
                    "\nProceed with Core Banking Push? (Y/N): ");

            String confirmation = scanner.nextLine();

            if (confirmation.equalsIgnoreCase("Y")) {

                loanService.processCoreBanking(
                        applicationId, performedBy);

            } else {
                System.out.println("Operation cancelled.");
            }

        } catch (NumberFormatException e) {

            System.out.println("Invalid Application ID.");

        } catch (Exception e) {

            System.out.println(
                    "Core Banking operation failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
