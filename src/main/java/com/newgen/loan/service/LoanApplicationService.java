
package com.newgen.loan.service;

import java.util.UUID;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

import com.newgen.loan.config.DBConnection;
import com.newgen.loan.dao.LoanApplicationDAO;
import com.newgen.loan.dao.ApplicationHistoryDAO;
import com.newgen.loan.dao.CustomerDAO;
import com.newgen.loan.dao.UtilityRunDAO;
import com.newgen.loan.model.Customer;
import com.newgen.loan.model.LoanApplication;
import com.newgen.loan.dao.PendingReviewDAO;
import com.newgen.loan.utility.PendingReviewCSVExporter;
import java.nio.file.Path;

public class LoanApplicationService {

    private final LoanApplicationDAO loanApplicationDAO =
            new LoanApplicationDAO();

    private final ApplicationHistoryDAO historyDAO =
            new ApplicationHistoryDAO();

    private final CustomerDAO customerDAO;
    private final LocalDate businessDate;

    private final UtilityRunDAO utilityRunDAO =
            new UtilityRunDAO();
    private final PendingReviewDAO pendingReviewDAO =
        new PendingReviewDAO();

    private final PendingReviewCSVExporter csvExporter =
        new PendingReviewCSVExporter();
    private final LoanEligibilityCalculator calculator =
            new LoanEligibilityCalculator();

    public LoanApplicationService() {
        this(LocalDate.now());
    }

    
    public LoanApplicationService(LocalDate businessDate) {
        this.customerDAO = new CustomerDAO();
        this.businessDate = businessDate;
    }

    
    private static final BigDecimal PERSONAL_MIN_AMOUNT =
            new BigDecimal("50000");

    private static final BigDecimal PERSONAL_MAX_AMOUNT =
            new BigDecimal("500000");

    private static final int PERSONAL_MIN_TENURE = 12;
    private static final int PERSONAL_MAX_TENURE = 60;

    private static final BigDecimal PERSONAL_MIN_INCOME =
            new BigDecimal("20000");

    private static final BigDecimal PERSONAL_INTEREST_RATE =
            new BigDecimal("12");

    private static final BigDecimal EDUCATION_MIN_AMOUNT =
            new BigDecimal("100000");

    private static final BigDecimal EDUCATION_MAX_AMOUNT =
            new BigDecimal("1000000");

    private static final int EDUCATION_MIN_TENURE = 12;
    private static final int EDUCATION_MAX_TENURE = 84;

    private static final BigDecimal EDUCATION_MIN_INCOME =
            new BigDecimal("15000");

    private static final BigDecimal EDUCATION_INTEREST_RATE =
            new BigDecimal("10");

            
    public boolean assessEligibility(LoanApplication application) {

        List<String> reasons = new ArrayList<>();

        
        Customer customer =
                customerDAO.findById(application.getCustomerId());

        if (customer == null) {
            reasons.add("Customer does not exist.");
        } else {
            validateCustomerAge(customer, reasons);
        }

        String product = application.getProduct() == null
                ? ""
                : application.getProduct().trim().toUpperCase();

        BigDecimal minAmount;
        BigDecimal maxAmount;
        int minTenure;
        int maxTenure;
        BigDecimal minIncome;
        BigDecimal interestRate;

        
        if (product.equals("PERSONAL")) {

            minAmount = PERSONAL_MIN_AMOUNT;
            maxAmount = PERSONAL_MAX_AMOUNT;
            minTenure = PERSONAL_MIN_TENURE;
            maxTenure = PERSONAL_MAX_TENURE;
            minIncome = PERSONAL_MIN_INCOME;
            interestRate = PERSONAL_INTEREST_RATE;

        } else if (product.equals("EDUCATION")) {

            minAmount = EDUCATION_MIN_AMOUNT;
            maxAmount = EDUCATION_MAX_AMOUNT;
            minTenure = EDUCATION_MIN_TENURE;
            maxTenure = EDUCATION_MAX_TENURE;
            minIncome = EDUCATION_MIN_INCOME;
            interestRate = EDUCATION_INTEREST_RATE;

        } else {

            reasons.add("Invalid loan product.");

            application.setEligibilityReasons(
                    String.join("; ", reasons));

            application.setEligible(false);

            return false;
        }

        application.setProduct(product);
        application.setAnnualInterestRate(interestRate);

        
        BigDecimal amount = application.getRequestedAmount();

        if (amount == null ||
                amount.compareTo(minAmount) < 0 ||
                amount.compareTo(maxAmount) > 0) {

            reasons.add("Requested amount must be between INR "
                    + minAmount + " and INR " + maxAmount + ".");
        }

        
        int tenure = application.getTenureMonths();

        if (tenure < minTenure || tenure > maxTenure) {

            reasons.add("Tenure must be between "
                    + minTenure + " and " + maxTenure + " months.");
        }

        
        BigDecimal income = application.getMonthlyIncome();

        if (income == null ||
                income.compareTo(BigDecimal.ZERO) <= 0) {

            reasons.add("Monthly income must be positive.");

        } else if (income.compareTo(minIncome) < 0) {

            reasons.add("Minimum monthly income required is INR "
                    + minIncome + ".");
        }

        
        BigDecimal obligations =
                application.getExistingMonthlyObligations();

        if (obligations == null ||
                obligations.compareTo(BigDecimal.ZERO) < 0) {

            reasons.add("Existing monthly obligations cannot be negative.");
        }

        
        if (amount != null &&
                amount.compareTo(BigDecimal.ZERO) > 0 &&
                tenure > 0) {

            BigDecimal emi = calculator.calculateEMI(
                    amount, interestRate, tenure);

            application.setProposedEmi(emi);

            
            if (income != null &&
                    income.compareTo(BigDecimal.ZERO) > 0 &&
                    obligations != null &&
                    obligations.compareTo(BigDecimal.ZERO) >= 0) {

                BigDecimal foir = calculator.calculateFOIR(
                        obligations, emi, income);

                application.setFoirPercentage(foir);

                if (!calculator.isFOIREligible(foir)) {
                    reasons.add(
                            "FOIR exceeds the permitted limit of 50%.");
                }
            }
        }

        
        boolean eligible = reasons.isEmpty();

        application.setEligible(eligible);

        application.setEligibilityReasons(
                eligible
                        ? "All eligibility checks passed."
                        : String.join("; ", reasons));

        return eligible;
    }

    
    private void validateCustomerAge(
            Customer customer, List<String> reasons) {

        LocalDate dob = customer.getDateOfBirth();

        if (dob == null) {
            reasons.add("Customer date of birth is required.");
            return;
        }

        if (dob.isAfter(businessDate)) {
            reasons.add("Date of birth cannot be in the future.");
            return;
        }

        int age = Period.between(dob, businessDate).getYears();

        if (age < 21 || age > 60) {
            reasons.add(
                    "Customer age must be between 21 and 60 years.");
        }
    }

    
    public boolean submitApplication(
            LoanApplication application,
            String performedBy) {

                
        assessEligibility(application);

        String newStatus =
                Boolean.TRUE.equals(application.getEligible())
                        ? "UNDER_REVIEW"
                        : "REJECTED";

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                
                boolean updated = loanApplicationDAO.updateAssessment(
                        connection, application, newStatus);

                if (!updated) {
                    connection.rollback();
                    System.out.println(
                            "Application submission failed.");
                    return false;
                }

                
                boolean historySaved = historyDAO.saveHistory(
                        connection,
                        application.getApplicationId(),
                        "SUBMISSION",
                        "DRAFT",
                        newStatus,
                        performedBy,
                        application.getEligibilityReasons()
                );

                if (!historySaved) {
                    connection.rollback();
                    System.out.println(
                            "Could not save application history.");
                    return false;
                }

                
                connection.commit();

                application.setStatus(newStatus);

                System.out.println(
                        "Application submitted successfully!");

                System.out.println(
                        "Application Number: "
                                + application.getApplicationNumber());

                System.out.println("Status: " + newStatus);

                System.out.println(
                        "Eligibility: "
                                + application.getEligibilityReasons());

                if (application.getProposedEmi() != null) {
                    System.out.println(
                            "Proposed EMI: INR "
                                    + application.getProposedEmi());
                }

                if (application.getFoirPercentage() != null) {
                    System.out.println(
                            "FOIR: "
                                    + application.getFoirPercentage() + "%");
                }

                return true;

            } catch (Exception e) {

                connection.rollback();

                System.out.println(
                        "Submission failed. Transaction rolled back: "
                                + e.getMessage());

                return false;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Database error during submission: "
                            + e.getMessage());

            return false;
        }
    }

    
    public boolean reviewApplication(
            int applicationId,
            String newStatus,
            String reviewerCode,
            String decisionReason) {

        newStatus = newStatus == null
                ? ""
                : newStatus.trim().toUpperCase();

        if (!"APPROVED".equals(newStatus)
                && !"REJECTED".equals(newStatus)) {

            System.out.println("Invalid review decision.");
            return false;
        }

        if (reviewerCode == null ||
                reviewerCode.trim().isEmpty()) {

            System.out.println("Reviewer code is required.");
            return false;
        }

        if ("REJECTED".equals(newStatus)
                && (decisionReason == null
                || decisionReason.trim().isEmpty())) {

            System.out.println("Rejection reason is required.");
            return false;
        }

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                boolean updated =
                        loanApplicationDAO.updateReviewDecision(
                                connection,
                                applicationId,
                                newStatus,
                                reviewerCode,
                                decisionReason
                        );

                if (!updated) {
                    connection.rollback();

                    System.out.println(
                            "Application not found or not under review.");

                    return false;
                }

                boolean historySaved = historyDAO.saveHistory(
                        connection,
                        applicationId,
                        "REVIEW_DECISION",
                        "UNDER_REVIEW",
                        newStatus,
                        reviewerCode,
                        decisionReason
                );

                if (!historySaved) {
                    connection.rollback();

                    System.out.println(
                            "Could not save review history.");

                    return false;
                }

                connection.commit();

                System.out.println(
                        "Review completed successfully!");

                System.out.println("New Status: " + newStatus);

                return true;

            } catch (Exception e) {

                connection.rollback();

                System.out.println(
                        "Review failed. Transaction rolled back: "
                                + e.getMessage());

                return false;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Database error during review: "
                            + e.getMessage());

            return false;
        }
    }

    
    public boolean disburseApplication(
            int applicationId,
            String performedBy) {

        String reference = "DISB-"
                + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase();

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                boolean disbursed =
                        loanApplicationDAO.disburseApprovedApplication(
                                connection,
                                applicationId,
                                reference);

                if (!disbursed) {
                    connection.rollback();

                    System.out.println(
                            "Disbursement failed. Application may not be APPROVED.");

                    return false;
                }

                boolean historySaved = historyDAO.saveHistory(
                        connection,
                        applicationId,
                        "DISBURSEMENT",
                        "APPROVED",
                        "DISBURSED",
                        performedBy,
                        "Loan disbursed. Reference: " + reference);

                if (!historySaved) {
                    connection.rollback();

                    System.out.println(
                            "Could not save disbursement history.");

                    return false;
                }

                connection.commit();

                System.out.println("Loan disbursed successfully!");
                System.out.println("Disbursement Reference: " + reference);
                System.out.println("New Status: DISBURSED");

                return true;

            } catch (Exception e) {

                connection.rollback();

                System.out.println(
                        "Disbursement failed. Transaction rolled back: "
                                + e.getMessage());

                return false;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Database error during disbursement: "
                            + e.getMessage());

            return false;
        }
    }

    
    public boolean processCoreBanking(
            int applicationId,
            String performedBy) {

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                boolean pushed = loanApplicationDAO.pushToCoreBanking(
                        connection, applicationId);

                if (!pushed) {
                    connection.rollback();

                    System.out.println(
                            "Core banking push failed. Application may not be DISBURSED.");

                    return false;
                }

                boolean updated =
                        loanApplicationDAO.updateCoreBankingStatus(
                                connection, applicationId);

                if (!updated) {
                    connection.rollback();

                    System.out.println(
                            "Could not update application status.");

                    return false;
                }

                boolean historySaved = historyDAO.saveHistory(
                        connection,
                        applicationId,
                        "CORE_BANKING_PUSH",
                        "DISBURSED",
                        "CORE_BANKING_PUSH",
                        performedBy,
                        "Loan details successfully pushed to core banking.");

                if (!historySaved) {
                    connection.rollback();

                    System.out.println(
                            "Could not save audit history.");

                    return false;
                }

                connection.commit();

                System.out.println(
                        "Core banking integration successful!");

                System.out.println("New Status: CORE_BANKING_PUSH");

                return true;

            } catch (Exception e) {

                connection.rollback();

                System.out.println(
                        "Core banking transaction rolled back: "
                                + e.getMessage());

                return false;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Core banking database error: "
                            + e.getMessage());

            return false;
        }
    }

    
    public boolean generateOverdueAlerts() {

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {

                int alertsCreated =
                        loanApplicationDAO.generateOverdueAlerts(
                                connection, businessDate);

                connection.commit();

                System.out.println(
                        "Overdue alert processing completed!");

                System.out.println(
                        "New alerts created: " + alertsCreated);

                return true;

            } catch (Exception e) {

                connection.rollback();

                System.out.println(
                        "Overdue alert processing failed: "
                                + e.getMessage());

                return false;
            }

        } catch (SQLException e) {

            System.out.println(
                    "Database error: " + e.getMessage());

            return false;
        }
    }

    
    
public boolean executeOverdueAlertUtility() {

    int runId = utilityRunDAO.startRun();

    if (runId == -1) {
        System.out.println("Could not start utility execution.");
        return false;
    }

    try {

        int alertsCreated;

        try (Connection connection = DBConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                alertsCreated =
                        loanApplicationDAO.generateOverdueAlerts(
                                connection, businessDate);

                connection.commit();

            } catch (Exception e) {
                connection.rollback();
                throw e;
            }
        }

        
        List<String[]> pendingReviews =
                pendingReviewDAO.getPendingReviews(businessDate);

                
        Path csvFile = csvExporter.exportPendingReviews(
                pendingReviews, businessDate);

                
        boolean logged = utilityRunDAO.finishRun(
                runId,
                "SUCCESS",
                pendingReviews.size(),
                alertsCreated,
                null
        );

        System.out.println("Utility execution completed!");
        System.out.println("Run ID: " + runId);
        System.out.println("Alerts Created: " + alertsCreated);
        System.out.println("Applications Processed: "
                + pendingReviews.size());
        System.out.println("CSV Report Generated: " + csvFile);

        return logged;

    } catch (Exception e) {

        utilityRunDAO.finishRun(
                runId,
                "FAILED",
                0,
                0,
                e.getMessage()
        );

        System.out.println(
                "Utility execution failed: " + e.getMessage());

        return false;
    }
}


    public boolean createDraft(LoanApplication application) {

        
        Customer customer =
                customerDAO.findById(application.getCustomerId());

        if (customer == null) {
            System.out.println("Customer does not exist.");
            return false;
        }

        
        String product = application.getProduct() == null
                ? ""
                : application.getProduct().trim().toUpperCase();

        if (!product.equals("PERSONAL")
                && !product.equals("EDUCATION")) {

            System.out.println("Invalid loan product.");
            return false;
        }

        application.setProduct(product);

        if (product.equals("PERSONAL")) {
            application.setAnnualInterestRate(
                    PERSONAL_INTEREST_RATE);
        } else {
            application.setAnnualInterestRate(
                    EDUCATION_INTEREST_RATE);
        }

        
        try {
            if (loanApplicationDAO.hasActiveApplication(
                    application.getCustomerId(), product)) {

                System.out.println(
                        "Customer already has an active application "
                                + "for this product.");
                return false;
            }
        } catch (SQLException e) {
            System.out.println(
                    "Could not verify existing applications. "
                            + "Draft creation cancelled: " + e.getMessage());
            return false;
        }

        
        String applicationNumber =
                "APP-" + UUID.randomUUID()
                        .toString().substring(0, 8).toUpperCase();

        application.setApplicationNumber(applicationNumber);

        
        application.setStatus("DRAFT");

        return loanApplicationDAO.saveDraft(application);
    }

    
    public java.util.List<Integer> findPendingCoreBankingApplications()
            throws SQLException {

        java.util.List<Integer> applicationIds =
                new java.util.ArrayList<>();

        String sql =
                "SELECT application_id "
                + "FROM loan_application "
                + "WHERE status = 'DISBURSED' "
                + "ORDER BY application_id";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                applicationIds.add(
                        rs.getInt("application_id"));
            }
        }

        return applicationIds;
    }
    
public int executeCoreDataPush(String performedBy) {

    int processedCount = 0;

    try {

        List<Integer> applicationIds =
                loanApplicationDAO.findPendingCoreBankingApplications();

        for (int applicationId : applicationIds) {

            try (Connection connection = DBConnection.getConnection()) {

                connection.setAutoCommit(false);

                try {

                        
                    boolean pushed =
                            loanApplicationDAO.pushToCoreBanking(
                                    connection, applicationId);

                    if (!pushed) {
                        connection.rollback();
                        continue;
                    }

                    
                    boolean updated =
                            loanApplicationDAO.updateCoreBankingStatus(
                                    connection, applicationId);

                    if (!updated) {
                        connection.rollback();
                        continue;
                    }

                    
                    boolean pushHistorySaved = historyDAO.saveHistory(
                            connection,
                            applicationId,
                            "CORE_BANKING_PUSH",
                            "DISBURSED",
                            "CORE_BANKING_PUSH",
                            performedBy,
                            "Loan details successfully pushed to core banking.");

                    if (!pushHistorySaved) {
                        connection.rollback();
                        continue;
                    }

                    
                    boolean exited =
                            loanApplicationDAO.updateExitStatus(
                                    connection, applicationId);

                    if (!exited) {
                        connection.rollback();
                        continue;
                    }

                    
                    boolean exitHistorySaved = historyDAO.saveHistory(
                            connection,
                            applicationId,
                            "EXIT",
                            "CORE_BANKING_PUSH",
                            "EXIT",
                            performedBy,
                            "Core Banking processing completed successfully.");

                    if (!exitHistorySaved) {
                        connection.rollback();
                        continue;
                    }

                    
                    connection.commit();

                    processedCount++;

                    System.out.println(
                            "Application " + applicationId
                                    + " successfully processed. Status: EXIT");

                } catch (Exception e) {

                    connection.rollback();

                    System.out.println(
                            "Processing failed for Application "
                                    + applicationId + ": " + e.getMessage());
                }

            } catch (SQLException e) {

                System.out.println(
                        "Database error for Application "
                                + applicationId + ": " + e.getMessage());
            }
        }

    } catch (SQLException e) {

        System.out.println(
                "Could not retrieve pending applications: "
                        + e.getMessage());
    }

    return processedCount;
}
}
