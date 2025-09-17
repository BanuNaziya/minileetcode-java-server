package com.minileetcode.handlers;

import com.minileetcode.AuthService;
import com.minileetcode.DatabaseManager;
import com.minileetcode.HtmlGenerator;
import com.minileetcode.models.Problem;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;
import java.io.OutputStream;
import java.util.List;
import java.util.Optional;

public class ProblemListHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        Optional<String> sessionIdOpt = AuthService.getSessionId(exchange);
        if (!sessionIdOpt.isPresent()) {
            exchange.getResponseHeaders().add("Location", "/login");
            exchange.sendResponseHeaders(302, -1);
            return;
        }

        Optional<Integer> userIdOpt = DatabaseManager.getUserIdFromSession(sessionIdOpt.get());
        if (!userIdOpt.isPresent()) {
            exchange.getResponseHeaders().add("Location", "/login");
            exchange.sendResponseHeaders(302, -1);
            return;
        }

        // We don't have username, but we can proceed. A real app would fetch it.
        List<Problem> problems = DatabaseManager.getAllProblems();
        String response = HtmlGenerator.getProblemListPage(problems, "User"); // Using a placeholder name
        
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(200, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}