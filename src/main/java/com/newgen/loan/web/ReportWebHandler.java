
package com.newgen.loan.web;

import com.newgen.loan.dao.ReportDAO;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.util.Map;

public class ReportWebHandler {

    private final ReportDAO reportDAO = new ReportDAO();

    public void registerRoutes(HttpServer server) {

        server.createContext("/api/reports/summary", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
                return;
            }

            Map<String, Object> report = reportDAO.getReportSummary();

            String json = "{"
                    + "\"totalCustomers\":" + report.getOrDefault("totalCustomers", 0) + ","
                    + "\"totalApplications\":" + report.getOrDefault("totalApplications", 0) + ","
                    + "\"approvedLoans\":" + report.getOrDefault("approvedLoans", 0) + ","
                    + "\"rejectedLoans\":" + report.getOrDefault("rejectedLoans", 0) + ","
                    + "\"disbursedLoans\":" + report.getOrDefault("disbursedLoans", 0) + ","
                    + "\"totalDisbursedAmount\":" + report.getOrDefault("totalDisbursedAmount", BigDecimal.ZERO)
                    + "}";

            byte[] response = json.getBytes("UTF-8");

            exchange.getResponseHeaders().set(
                    "Content-Type", "application/json; charset=UTF-8"
            );

            exchange.sendResponseHeaders(200, response.length);

            try (OutputStream output = exchange.getResponseBody()) {
                output.write(response);
            }
        });
    }
}
