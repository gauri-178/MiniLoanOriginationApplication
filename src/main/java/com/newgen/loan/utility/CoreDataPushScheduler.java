
package com.newgen.loan.utility;

import com.newgen.loan.service.LoanApplicationService;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class CoreDataPushScheduler {

    private final LoanApplicationService loanService;

    private ScheduledExecutorService scheduler;

    public CoreDataPushScheduler(LoanApplicationService loanService) {
        this.loanService = loanService;
    }

    public void start() {

        if (scheduler != null && !scheduler.isShutdown()) {
            return;
        }

        int intervalSeconds = Integer.getInteger(
                "loan.corePush.intervalSeconds", 60);

        scheduler = Executors.newSingleThreadScheduledExecutor();

        scheduler.scheduleWithFixedDelay(() -> {

            try {
                System.out.println("\n===== CORE DATA PUSH UTILITY =====");

                int processed = loanService.executeCoreDataPush(
                        "CORE_DATA_PUSH");

                System.out.println(
                        "Applications processed: " + processed);

            } catch (Exception e) {
                System.out.println(
                        "Core Data Push utility error: " + e.getMessage());
            }

        }, 0, intervalSeconds, TimeUnit.SECONDS);

        System.out.println(
                "Core Data Push Scheduler started. Interval: "
                        + intervalSeconds + " seconds.");
    }

    public void stop() {

        if (scheduler != null) {
            scheduler.shutdownNow();
            System.out.println("Core Data Push Scheduler stopped.");
        }
    }
}
