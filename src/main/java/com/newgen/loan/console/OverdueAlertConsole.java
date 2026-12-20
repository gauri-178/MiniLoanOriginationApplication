
package com.newgen.loan.console;

import com.newgen.loan.service.LoanApplicationService;

public class OverdueAlertConsole {

    public static void run() {

        LoanApplicationService loanService =
                new LoanApplicationService();

        System.out.println(
                "\n===== OVERDUE APPLICATION ALERTS =====");

        boolean success = loanService.generateOverdueAlerts();

        if (success) {
            System.out.println(
                    "Alert generation process finished.");
        } else {
            System.out.println(
                    "Alert generation process failed.");
        }
    }

    public static void main(String[] args) {
        run();
    }
}
