
package com.newgen.loan.console;

import com.newgen.loan.dao.ReportDAO;
import java.util.Scanner;

public class ReportConsole {

    public static void run(Scanner scanner) {

        ReportDAO reportDAO = new ReportDAO();

        System.out.println("\n===== LOAN REPORTING SYSTEM =====");
        System.out.println("1. Application Register");
        System.out.println("2. Product Pipeline");
        System.out.println("3. Date-wise Disbursement");
        System.out.println("4. Branch-wise Disbursement");
        System.out.println("5. Overdue Reviews");
        System.out.println("6. Customers Without Disbursement");
        System.out.println("7. Repeat Applicants");
        System.out.println("8. Branch-wise Product Pipeline");
        System.out.println("9. Monthly Disbursement");
        System.out.println("10. Monthly Branch-wise Disbursement");
        System.out.println("11. Quarterly Disbursement");
        System.out.println("12. Quarterly Branch-wise Disbursement");

        System.out.print("\nEnter report number: ");

        String choice = scanner.nextLine().trim();

        try {

            switch (choice) {

                case "1":
                    System.out.print(
                            "Enter product (PERSONAL/EDUCATION), or ALL: ");
                    String product = scanner.nextLine().trim();

                    System.out.print("Enter status, or ALL: ");
                    String status = scanner.nextLine().trim();

                    reportDAO.applicationRegister(
                            product.equalsIgnoreCase("ALL") ? null : product,
                            status.equalsIgnoreCase("ALL") ? null : status);
                    break;

                case "2":
                    reportDAO.productPipeline();
                    break;

                case "3":
                case "4":
                    System.out.print("Enter start date (YYYY-MM-DD): ");
                    String startDate = scanner.nextLine();

                    System.out.print("Enter end date (YYYY-MM-DD): ");
                    String endDate = scanner.nextLine();

                    if (choice.equals("3")) {
                        reportDAO.dateWiseDisbursement(startDate, endDate);
                    } else {
                        reportDAO.branchWiseDisbursement(startDate, endDate);
                    }
                    break;

                case "9":
                case "10":
                case "11":
                case "12":
                    System.out.print("Enter start date (YYYY-MM-DD): ");
                    String periodStart = scanner.nextLine().trim();
                    System.out.print("Enter end date (YYYY-MM-DD): ");
                    String periodEnd = scanner.nextLine().trim();
                    switch (choice) {
                        case "9":
                            reportDAO.monthlyDisbursement(periodStart, periodEnd);
                            break;
                        case "10":
                            reportDAO.monthlyBranchWiseDisbursement(periodStart, periodEnd);
                            break;
                        case "11":
                            reportDAO.quarterlyDisbursement(periodStart, periodEnd);
                            break;
                        case "12":
                            reportDAO.quarterlyBranchWiseDisbursement(periodStart, periodEnd);
                            break;
                        default:
                            break;
                    }
                    break;

                case "5":
                    reportDAO.overdueReviews();
                    break;

                case "6":
                    reportDAO.customersWithoutDisbursement();
                    break;

                case "7":
                    reportDAO.repeatApplicants();
                    break;

                case "8":
                    reportDAO.branchWiseProductPipeline();
                    break;

                default:
                    System.out.println("Invalid report selection.");
            }

        } catch (Exception e) {

            System.out.println(
                    "Report execution failed: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        run(new Scanner(System.in));
    }
}
