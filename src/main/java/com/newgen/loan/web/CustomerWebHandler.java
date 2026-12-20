
package com.newgen.loan.web;

import com.newgen.loan.dao.CustomerDAO;
import com.newgen.loan.model.Customer;
import com.newgen.loan.service.CustomerService;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class CustomerWebHandler {

    private final CustomerService customerService = new CustomerService();
    private final CustomerDAO customerDAO = new CustomerDAO();

    public void registerRoutes(HttpServer server) {

        server.createContext("/api/customers/register", exchange -> {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                send(exchange, 405, "{\"message\":\"Method not allowed\"}");
                return;
            }

            try {
                Map<String, String> data = readForm(exchange);

                Customer customer = new Customer(
                    data.get("name"),
                    LocalDate.parse(data.get("dob")),
                    data.get("mobile"),
                    data.get("address"),
                    data.get("kyc")
                );

                boolean success = customerService.registerCustomer(customer);

                if (success) {
                    send(exchange, 200,
                        "{\"message\":\"Customer registered successfully! ID: "
                        + customer.getCustomerId() + "\"}");
                } else {
                    send(exchange, 400,
                        "{\"message\":\"Registration failed. Check customer details or mobile number.\"}");
                }

            } catch (Exception e) {
                send(exchange, 400,
                    "{\"message\":\"Invalid customer details. Please check the form.\"}");
            }
        });

        server.createContext("/api/customers/search", exchange -> {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                send(exchange, 405, "{\"message\":\"Method not allowed\"}");
                return;
            }

            try {
                Map<String, String> data = readForm(exchange);
                Customer customer = customerDAO.findByMobile(data.get("mobile"));

                if (customer == null) {
                    send(exchange, 404,
                        "{\"message\":\"Customer not found.\"}");
                } else {
                    String response = "{"
                        + "\"customerId\":" + customer.getCustomerId() + ","
                        + "\"name\":\"" + escape(customer.getName()) + "\","
                        + "\"dob\":\"" + customer.getDateOfBirth() + "\","
                        + "\"mobile\":\"" + escape(customer.getMobile()) + "\","
                        + "\"address\":\"" + escape(customer.getAddress()) + "\","
                        + "\"kyc\":\"" + escape(customer.getKycDetails()) + "\""
                        + "}";

                    send(exchange, 200, response);
                }

            } catch (Exception e) {
                send(exchange, 400,
                    "{\"message\":\"Unable to search customer.\"}");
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
                parts[0], StandardCharsets.UTF_8
            );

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
            "Content-Type", "application/json; charset=UTF-8"
        );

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
