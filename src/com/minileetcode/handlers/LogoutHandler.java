package com.minileetcode.handlers;

import com.minileetcode.AuthService;
import com.minileetcode.DatabaseManager;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import java.io.IOException;

public class LogoutHandler implements HttpHandler {
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        // 1. Find the session ID from the browser's cookie.
        AuthService.getSessionId(exchange).ifPresent(sessionId -> {
            // 2. If a session ID exists, delete it from the database.
            // This invalidates the session on the server side.
            DatabaseManager.deleteSession(sessionId);
        });

        // 3. Tell the browser to delete its session cookie immediately.
        // `Max-Age=0` means the cookie expires instantly.
        exchange.getResponseHeaders().add("Set-Cookie", "sessionId=; Path=/; Max-Age=0");

        // 4. Redirect the browser back to the login page.
        exchange.getResponseHeaders().add("Location", "/login");
        exchange.sendResponseHeaders(32, -1); // 302 is the status code for redirect
    }
}