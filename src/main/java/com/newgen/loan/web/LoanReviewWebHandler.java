
package com.newgen.loan.web;

import com.newgen.loan.service.LoanApplicationService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class LoanReviewWebHandler {

    private final LoanApplicationService service =
            new LoanApplicationService();

    public void registerRoutes(HttpServer server) {

        server.createContext("/api/loans/review", exchange -> {

            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                send(exchange, 405, "{\"message\":\"Method not allowed\"}");
                return;
            }

            try {
                Map<String, String> data = readForm(exchange);

                int applicationId =
                        Integer.parseInt(data.get("applicationId"));

                String decision = data.get("decision");
                String reviewerCode = data.get("reviewerCode");
                String reason = data.get("reason");

                boolean success = service.reviewApplication(
                        applicationId,
                        decision,
                        reviewerCode,
                        reason
                );

                if (success) {
                    send(exchange, 200,
                            "{\"message\":\"Application review completed successfully!\"}");
                } else {
                    send(exchange, 400,
                            "{\"message\":\"Review failed. Check the application ID, status and decision details.\"}");
                }

            } catch (Exception e) {
                send(exchange, 400,
                        "{\"message\":\"Invalid review details.\"}");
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
}
