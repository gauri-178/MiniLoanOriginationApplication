
package com.newgen.loan;

import com.newgen.loan.config.DBConnection;
import com.newgen.loan.console.CustomerConsole;
import com.newgen.loan.console.CustomerSearchConsole;
import com.newgen.loan.console.LoanApplicationConsole;
import com.newgen.loan.console.LoanReviewConsole;
import com.newgen.loan.console.LoanDisbursementConsole;
import com.newgen.loan.console.CoreBankingConsole;
import com.newgen.loan.console.CoreDataPushConsole;
import com.newgen.loan.console.OverdueAlertConsole;
import com.newgen.loan.console.UtilityConsole;
import com.newgen.loan.console.ReportConsole;
import java.util.Scanner;

public class App {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);

        while (true) {

            System.out.println("\n====================================");
            System.out.println("     MINI LOAN ORIGINATION SYSTEM");
            System.out.println("====================================");

            System.out.println("1. Customer Registration");
            System.out.println("2. Customer Search");
            System.out.println("3. Create Loan Application");
            System.out.println("4. Loan Application Review");
            System.out.println("5. Loan Disbursement");
            System.out.println("6. Manual Core Banking Integration");
            System.out.println("7. Automatic Core Data Push Utility");
            System.out.println("8. Overdue Alert Generation");
            System.out.println("9. Pending Review Utility");
            System.out.println("10. Loan Reports");
            System.out.println("0. Exit");

            System.out.print("\nEnter your choice: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {


                case "1":CustomerConsole.run(scanner);
                    break;

                case "2":CustomerSearchConsole.run(scanner);
                    break;

                case "3":
                    LoanApplicationConsole.run(scanner);
                    break;

                case "4":
                    LoanReviewConsole.run(scanner);
                    break;

                case "5":LoanDisbursementConsole.run(scanner);
                    break;

                case "6":
                    CoreBankingConsole.run(scanner);
                    break;

                case "7":
                    CoreDataPushConsole.run(scanner);
                    break;

                case "8":
                    OverdueAlertConsole.run();
                    break;

                case "9":
                    UtilityConsole.run(scanner);
                    break;

                case "10":
                    ReportConsole.run(scanner);
                    break;

                case "0":
                    System.out.println("Thank you for using Mini Loan Origination System!");

                    scanner.close();
                    DBConnection.shutdown();
                    return;

                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
    }
}
