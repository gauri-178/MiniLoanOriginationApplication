
package com.newgen.loan.utility;

import com.newgen.loan.service.LoanApplicationService;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class PendingReviewScheduler {

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private final LoanApplicationService loanService;

    public PendingReviewScheduler(LoanApplicationService loanService) {
        this.loanService = loanService;
    }

    public void start() {

        
        String configuredTime =
                System.getProperty("loan.utility.runTime", "09:00");

        LocalTime runTime = LocalTime.parse(configuredTime);

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime nextRun = now.toLocalDate().atTime(runTime);

        if (!nextRun.isAfter(now)) {
            nextRun = nextRun.plusDays(1);
        }

        long initialDelay =
                Duration.between(now, nextRun).getSeconds();

        System.out.println("Pending Review Scheduler started.");
        System.out.println("Daily run time: " + runTime);
        System.out.println("Next execution: " + nextRun);

        scheduler.scheduleAtFixedRate(
                () -> {
                    System.out.println(
                            "\n===== AUTOMATIC UTILITY EXECUTION =====");

                    loanService.executeOverdueAlertUtility();
                },
                initialDelay,
                TimeUnit.DAYS.toSeconds(1),
                TimeUnit.SECONDS
        );
    }

    public void stop() {
        scheduler.shutdown();
    }
}
