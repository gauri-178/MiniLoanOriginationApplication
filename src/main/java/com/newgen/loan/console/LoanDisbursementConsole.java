
package com.newgen.loan.console;

import com.newgen.loan.service.LoanApplicationService;
import java.util.Scanner;

public class LoanDisbursementConsole {

    public static void run(Scanner scanner) {

        LoanApplicationService loanService =
                new LoanApplicationService();

        System.out.println("\n===== LOAN DISBURSEMENT =====");

        try {

            System.out.print("Enter Application ID: ");
            int applicationId =
                    Integer.parseInt(scanner.nextLine());

            System.out.print("Enter Operator Code: ");
            String performedBy = scanner.nextLine();

            System.out.print(
                    "\nAre you sure you want to disburse this loan? (Y/N): ");

            String confirmation = scanner.nextLine();

            if (confirmation.equalsIgnoreCase("Y")) {

                loanService.disburseApplication(
                        applicationId, performedBy);

            } else {
                System.out.println("Disbursement cancelled.");
            }

        } catch (NumberFormatException e) {

            System.out.println("Invalid Application ID.");

        } catch (Exception e) {

            System.out.println(
                    "Disbursement failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
