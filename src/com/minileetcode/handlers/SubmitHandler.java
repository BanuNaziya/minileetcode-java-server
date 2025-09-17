package com.minileetcode.handlers;

import com.minileetcode.AuthService;
import com.minileetcode.DatabaseManager;
import com.minileetcode.HtmlGenerator;
import com.minileetcode.models.Problem;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class SubmitHandler implements HttpHandler {
    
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
        
        if (!"POST".equals(exchange.getRequestMethod())) {
            exchange.sendResponseHeaders(405, -1); // Method Not Allowed
            return;
        }
        
        Map<String, String> params = parseFormData(exchange);
        int problemId = Integer.parseInt(params.get("problemId"));
        String userCode = params.get("code");
        
        // This is still a placeholder. A real implementation is very complex.
        String result = executeCode(userCode);
        
        Optional<Problem> problemOpt = DatabaseManager.getProblemById(problemId);
        if (problemOpt.isPresent()) {
            String response = HtmlGenerator.getProblemViewPage(problemOpt.get(), userCode, result);
            sendResponse(exchange, 200, response);
        } else {
            sendResponse(exchange, 404, "<h1>Problem not found</h1>");
        }
    }
    
    // Placeholder code executor
    private String executeCode(String code) {
        if (code == null || code.trim().isEmpty() || code.contains("// Your code here")) {
            return "Execution Failed: Code is empty or unchanged.";
        }
        // Simple logic for demonstration
        if (code.length() > 50) {
            return "Status: Accepted\nAll test cases passed!";
        } else {
            return "Status: Wrong Answer\nTest case 1 failed.";
        }
    }

    private void sendResponse(HttpExchange exchange, int code, String body) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(code, body.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body.getBytes());
        }
    }
    
    private Map<String, String> parseFormData(HttpExchange exchange) throws IOException {
        // (This method is identical to the one in LoginHandler)
        String body;
        try (InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8);
             BufferedReader br = new BufferedReader(isr)) {
            body = br.lines().collect(Collectors.joining("\n"));
        }
        Map<String, String> map = new HashMap<>();
        String[] pairs = body.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=", 2);
            if (keyValue.length == 2) {
                map.put(URLDecoder.decode(keyValue[0], "UTF-8"), URLDecoder.decode(keyValue[1], "UTF-8"));
            }
        }
        return map;
    }
}