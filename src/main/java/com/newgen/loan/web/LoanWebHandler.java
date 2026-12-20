
package com.newgen.loan.web;

import com.newgen.loan.model.LoanApplication;
import com.newgen.loan.service.LoanApplicationService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class LoanWebHandler {

    private final LoanApplicationService loanService =
            new LoanApplicationService();

    public void registerRoutes(HttpServer server) {

        server.createContext("/api/loans/create", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                send(exchange, 405, "{\"message\":\"Method not allowed\"}");
                return;
            }

            try {
                Map<String, String> data = readForm(exchange);

                LoanApplication application = new LoanApplication();

                application.setCustomerId(
                    Integer.parseInt(data.get("customerId")));

                application.setProduct(data.get("product"));

                application.setBranchCode(data.get("branchCode"));
                application.setBranchName(data.get("branchName"));

                application.setRequestedAmount(
                    new BigDecimal(data.get("amount")));

                application.setTenureMonths(
                    Integer.parseInt(data.get("tenure")));

                application.setMonthlyIncome(
                    new BigDecimal(data.get("income")));

                application.setExistingMonthlyObligations(
                    new BigDecimal(data.get("obligations")));

                // Create draft
                boolean created = loanService.createDraft(application);

                if (!created) {
                    send(exchange, 400,
                        "{\"message\":\"Could not create application. Check customer ID or existing active application.\"}");
                    return;
                }

                // Submit and assess eligibility
                boolean submitted = loanService.submitApplication(
                    application, "WEB_USER");

                if (!submitted) {
                    send(exchange, 400,
                        "{\"message\":\"Application submission failed.\"}");
                    return;
                }

                String response = "{"
                    + "\"message\":\"Application processed successfully!\","
                    + "\"applicationId\":" + application.getApplicationId() + ","
                    + "\"applicationNumber\":\""
                    + application.getApplicationNumber() + "\","
                    + "\"status\":\"" + application.getStatus() + "\","
                    + "\"emi\":\"" + application.getProposedEmi() + "\","
                    + "\"foir\":\"" + application.getFoirPercentage() + "\","
                    + "\"reason\":\""
                    + escape(application.getEligibilityReasons()) + "\""
                    + "}";

                send(exchange, 200, response);

            } catch (Exception e) {
                send(exchange, 400,
                    "{\"message\":\"Invalid application details. Please check your inputs.\"}");
            }
        });
    }

    private Map<String, String> readForm(HttpExchange exchange)
            throws IOException {

        String body = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> data = new HashMap<>();

        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);

            String key = URLDecoder.decode(
                parts[0], StandardCharsets.UTF_8);

            String value = parts.length > 1
                ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8)
                : "";

            data.put(key, value);
        }

        return data;
    }

    private void send(HttpExchange exchange, int status, String response)
            throws IOException {

        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type", "application/json; charset=UTF-8");

        exchange.sendResponseHeaders(status, bytes.length);

        try (var output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private String escape(String value) {
        if (value == null) return "";

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}
