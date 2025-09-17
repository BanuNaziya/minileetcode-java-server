package com.minileetcode;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseTest {

    public static void main(String[] args) {
        System.out.println("Attempting to connect to the database...");

        // IMPORTANT: Use your verified absolute path
        String dbUrl = "jdbc:sqlite:C:\\\\Users\\\\Venkatesh\\\\Contacts\\\\Desktop\\\\minileetcode\\\\db\\\\coding_platform.db";

        Connection conn = null;
        try {
            Class.forName("org.sqlite.JDBC");
            conn = DriverManager.getConnection(dbUrl);

            System.out.println("----------------------------------------");
            System.out.println(">>> CONNECTION SUCCESSFUL! <<<");
            System.out.println("----------------------------------------\n");

            // --- Part 1: List all tables in the database ---
            System.out.println("--- DETECTED TABLES ---");
            DatabaseMetaData metaData = conn.getMetaData();
            ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});
            while (tables.next()) {
                System.out.println("Table Found: " + tables.getString("TABLE_NAME"));
            }
            System.out.println("-----------------------\n");


            // --- Part 2: Print all users from the 'users' table ---
            System.out.println("--- DATA IN 'users' TABLE ---");
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT id, username, password_hash FROM users")) {
                
                boolean foundUsers = false;
                while (rs.next()) {
                    foundUsers = true;
                    System.out.printf("User ID: %d, Username: %s, Hash: %s%n",
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"));
                }
                if (!foundUsers) {
                    System.out.println("The 'users' table is currently empty.");
                }
            }
            System.out.println("-----------------------------\n");
            
        } catch (ClassNotFoundException e) {
            System.err.println("!!! TEST FAILED: Driver class not found. Check classpath.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("!!! TEST FAILED: SQL Exception. Check path and table names.");
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                    System.out.println("Connection closed.");
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        }
    }
}