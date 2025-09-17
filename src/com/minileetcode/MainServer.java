package com.minileetcode;

import com.minileetcode.handlers.*;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

public class MainServer {
    public static void main(String[] args) throws IOException {
        int port = 8000;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Public routes
        server.createContext("/login", new LoginHandler());
        server.createContext("/signup", new SignupHandler());
        server.createContext("/style.css", new StyleHandler());

        // Authenticated routes
        server.createContext("/", new ProblemListHandler());
        server.createContext("/problem", new ProblemViewHandler());
        server.createContext("/submit", new SubmitHandler());
        server.createContext("/logout", new LogoutHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Server started on port: " + port);
    }
}