package com.minileetcode.handlers;

import com.minileetcode.AuthService;
import com.minileetcode.DatabaseManager;
import com.minileetcode.HtmlGenerator;
import com.minileetcode.models.User;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class LoginHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if ("GET".equals(exchange.getRequestMethod())) {
            // This part handles showing the login page initially.
            String response = HtmlGenerator.getAuthPage("Login", "/login", "/signup", "Need an account? Sign Up", null);
            sendResponse(exchange, 200, response);

        } else if ("POST".equals(exchange.getRequestMethod())) {
            // This part handles the form submission when the user clicks "Login".
            Map<String, String> params = parseFormData(exchange);
            String username = params.get("username");
            String password = params.get("password");

            // --- ADD THESE LINES FOR DEBUGGING ---
            System.out.println("--- LOGIN ATTEMPT ---");
            System.out.println("Username entered: '" + username + "'");
            String enteredPasswordHash = AuthService.hashPassword(password);
            System.out.println("Hash of password entered: " + enteredPasswordHash);
            // ------------------------------------

            Optional<User> userOpt = DatabaseManager.getUser(username);

            if (userOpt.isPresent()) { // Check if the user was found in the database first
                
                // --- ADD THIS LINE FOR DEBUGGING ---
                System.out.println("User found in DB. Stored hash: " + userOpt.get().passwordHash);
                // ------------------------------------

                // Now, compare the hash of the password they typed with the hash stored in the DB
                if (userOpt.get().passwordHash.equals(enteredPasswordHash)) {
                    // SUCCESS: The hashes match!
                    System.out.println("SUCCESS: Password hashes match. Creating session.");
                    System.out.println("-----------------------");
                    String sessionId = DatabaseManager.createSession(userOpt.get().id);
                    exchange.getResponseHeaders().add("Set-Cookie", "sessionId=" + sessionId + "; Path=/");
                    exchange.getResponseHeaders().add("Location", "/"); // Redirect to problem list
                    exchange.sendResponseHeaders(302, -1);
                } else {
                    // FAILURE: User was found, but the password hashes do NOT match.
                    System.out.println("FAILURE: Password hashes do not match.");
                    System.out.println("-----------------------");
                    String response = HtmlGenerator.getAuthPage("Login", "/login", "/signup", "Need an account? Sign Up", "Invalid username or password.");
                    sendResponse(exchange, 401, response);
                }
            } else {
                // FAILURE: The username was not found in the database at all.
                System.out.println("FAILURE: User '" + username + "' not found in database.");
                System.out.println("-----------------------");
                String response = HtmlGenerator.getAuthPage("Login", "/login", "/signup", "Need an account? Sign Up", "Invalid username or password.");
                sendResponse(exchange, 401, response);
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