
package com.newgen.loan.web;

import com.newgen.loan.service.CoreBankingService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class CoreBankingWebHandler {

    private final CoreBankingService service =
            new CoreBankingService();

    public void registerRoutes(HttpServer server) {

        server.createContext("/api/core-banking", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                send(exchange, 405,
                        "{\"message\":\"Method not allowed\"}");
                return;
            }

            try {
                List<String[]> records = service.getAllRecords();

                StringBuilder json = new StringBuilder("[");
                boolean first = true;

                for (String[] record : records) {

                    if (!first) {
                        json.append(",");
                    }

                    first = false;

                    json.append("{")
                        .append("\"applicationId\":")
                        .append(record[0])
                        .append(",\"customerId\":")
                        .append(record[1])
                        .append(",\"customerName\":\"")
                        .append(escape(record[2]))
                        .append("\",\"address\":\"")
                        .append(escape(record[3]))
                        .append("\",\"dob\":\"")
                        .append(escape(record[4]))
                        .append("\",\"kyc\":\"")
                        .append(escape(record[5]))
                        .append("\",\"approvedAmount\":")
                        .append(record[6])
                        .append(",\"disbursedAmount\":")
                        .append(record[7])
                        .append(",\"disbursedDate\":\"")
                        .append(escape(record[8]))
                        .append("\"}");
                }

                json.append("]");

                send(exchange, 200, json.toString());

            } catch (Exception e) {
                send(exchange, 500,
                        "{\"message\":\"Unable to fetch Core Banking records.\"}");
            }
        });
    }

    private String escape(String value) {
        if (value == null) return "";

        return value.replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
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
}
