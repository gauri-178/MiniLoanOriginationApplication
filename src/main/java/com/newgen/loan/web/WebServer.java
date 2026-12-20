
package com.newgen.loan.web;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;

public class WebServer {

    public static void main(String[] args) throws IOException {

        HttpServer server = HttpServer.create(
            new InetSocketAddress(8081), 0
        );

        server.createContext("/", exchange -> {
            serveFile(exchange);
        });

       CustomerWebHandler customerHandler = new CustomerWebHandler();
customerHandler.registerRoutes(server);

LoanWebHandler loanHandler = new LoanWebHandler();
loanHandler.registerRoutes(server);

LoanReviewWebHandler reviewHandler = new LoanReviewWebHandler();
reviewHandler.registerRoutes(server);

DisbursementWebHandler disbursementHandler =
        new DisbursementWebHandler();

disbursementHandler.registerRoutes(server);

CoreBankingWebHandler coreBankingHandler =
        new CoreBankingWebHandler();

coreBankingHandler.registerRoutes(server);

ReportWebHandler reportHandler = new ReportWebHandler();
reportHandler.registerRoutes(server);
        server.setExecutor(null);
        server.start();

        System.out.println("Server running at http://localhost:8081");
    }

    private static void serveFile(HttpExchange exchange)
            throws IOException {

        String requestedPath = exchange.getRequestURI().getPath();

        if (requestedPath.equals("/")) {
            requestedPath = "/index.html";
        }

        Path filePath = Path.of(
            "src/main/resources/static",
            requestedPath.substring(1)
        ).normalize();

        Path basePath = Path.of(
            "src/main/resources/static"
        ).toAbsolutePath().normalize();

        if (!filePath.toAbsolutePath().normalize().startsWith(basePath)
                || !Files.exists(filePath)
                || Files.isDirectory(filePath)) {

            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }

        String contentType = "text/plain";

        if (requestedPath.endsWith(".html")) {
            contentType = "text/html; charset=UTF-8";
        } else if (requestedPath.endsWith(".css")) {
            contentType = "text/css; charset=UTF-8";
        } else if (requestedPath.endsWith(".js")) {
            contentType = "application/javascript; charset=UTF-8";
        }

        byte[] response = Files.readAllBytes(filePath);

        exchange.getResponseHeaders().set(
            "Content-Type", contentType
        );

        exchange.sendResponseHeaders(200, response.length);

        try (OutputStream output = exchange.getResponseBody()) {
            output.write(response);
        }
    }
}
