package com.minileetcode.handlers;

import com.minileetcode.AuthService;
import com.minileetcode.DatabaseManager;
import com.minileetcode.HtmlGenerator;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class SignupHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            String response = HtmlGenerator.getAuthPage("Sign Up", "/signup", "/login", "Already have an account? Login", null);
            sendResponse(exchange, 200, response);
        } else if ("POST".equals(exchange.getRequestMethod())) {
            Map<String, String> params = parseFormData(exchange);
            String username = params.get("username");
            String password = params.get("password");

            if (username == null || password == null || username.trim().isEmpty() || password.trim().isEmpty()) {
                 String response = HtmlGenerator.getAuthPage("Sign Up", "/signup", "/login", "Already have an account? Login", "Username and password cannot be empty.");
                 sendResponse(exchange, 400, response);
                 return;
            }

            if (DatabaseManager.getUser(username).isPresent()) {
                String response = HtmlGenerator.getAuthPage("Sign Up", "/signup", "/login", "Already have an account? Login", "Username already exists.");
                sendResponse(exchange, 409, response);
            } else {
                String passwordHash = AuthService.hashPassword(password);
                DatabaseManager.addUser(username, passwordHash);
                exchange.getResponseHeaders().add("Location", "/login");
                exchange.sendResponseHeaders(302, -1); // Redirect to login
            }
        }
    }

    private void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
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