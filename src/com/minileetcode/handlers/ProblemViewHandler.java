package com.minileetcode.handlers;

import com.minileetcode.AuthService;
import com.minileetcode.DatabaseManager;
import com.minileetcode.HtmlGenerator;
import com.minileetcode.models.Problem;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.util.Optional;

public class ProblemViewHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // Authentication Check
        if (AuthService.getSessionId(exchange)
            .flatMap(DatabaseManager::getUserIdFromSession)
            .isEmpty()) {
            exchange.getResponseHeaders().add("Location", "/login");
            exchange.sendResponseHeaders(302, -1);
            return;
        }

        // Get problem ID from query
        String query = exchange.getRequestURI().getQuery();
        if (query == null || !query.startsWith("id=")) {
            sendError(exchange, 400, "Bad Request: Missing problem ID");
            return;
        }
        int problemId = Integer.parseInt(query.substring(3));

        Optional<Problem> problemOpt = DatabaseManager.getProblemById(problemId);
        if (problemOpt.isPresent()) {
            String response = HtmlGenerator.getProblemViewPage(problemOpt.get(), null, null);
            sendResponse(exchange, 200, response);
        } else {
            sendError(exchange, 404, "Not Found: Problem does not exist");
        }
    }
    
    private void sendResponse(HttpExchange exchange, int code, String body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(code, body.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body.getBytes());
        }
    }

    private void sendError(HttpExchange exchange, int code, String message) throws IOException {
        sendResponse(exchange, code, "<h1>" + message + "</h1>");
    }
}