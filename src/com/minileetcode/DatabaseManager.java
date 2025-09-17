package com.minileetcode;

import com.minileetcode.models.Problem;
import com.minileetcode.models.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:C:\\Users\\Venkatesh\\Contacts\\Desktop\\minileetcode\\db\\coding_platform.db";

    private static Connection connect() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    // USER METHODS
    public static boolean addUser(String username, String passwordHash) {
        String sql = "INSERT INTO users(username, password_hash) VALUES(?,?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            pstmt.setString(2, passwordHash);
            pstmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.err.println("Error adding user: " + e.getMessage());
            return false;
        }
    }

    public static Optional<User> getUser(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.id = rs.getInt("id");
                user.username = rs.getString("username");
                user.passwordHash = rs.getString("password_hash");
                return Optional.of(user);
            }
        } catch (SQLException e) {
            System.err.println("Error getting user: " + e.getMessage());
        }
        return Optional.empty();
    }

    // SESSION METHODS
    public static String createSession(int userId) {
        String sessionId = UUID.randomUUID().toString();
        String sql = "INSERT INTO sessions(session_id, user_id) VALUES(?,?)";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, sessionId);
            pstmt.setInt(2, userId);
            pstmt.executeUpdate();
            return sessionId;
        } catch (SQLException e) {
            System.err.println("Error creating session: " + e.getMessage());
            return null;
        }
    }
    
    public static Optional<Integer> getUserIdFromSession(String sessionId) {
        String sql = "SELECT user_id FROM sessions WHERE session_id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, sessionId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return Optional.of(rs.getInt("user_id"));
            }
        } catch (SQLException e) {
            System.err.println("Error validating session: " + e.getMessage());
        }
        return Optional.empty();
    }

    public static void deleteSession(String sessionId) {
        String sql = "DELETE FROM sessions WHERE session_id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, sessionId);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.err.println("Error deleting session: " + e.getMessage());
        }
    }

    // PROBLEM METHODS
    public static List<Problem> getAllProblems() {
        String sql = "SELECT id, title FROM problems ORDER BY id";
        List<Problem> problems = new ArrayList<>();
        try (Connection conn = connect(); Statement stmt = conn.createStatement(); ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Problem problem = new Problem();
                problem.id = rs.getInt("id");
                problem.title = rs.getString("title");
                problems.add(problem);
            }
        } catch (SQLException e) {
            System.err.println("Error getting all problems: " + e.getMessage());
        }
        return problems;
    }

    public static Optional<Problem> getProblemById(int id) {
        String sql = "SELECT * FROM problems WHERE id = ?";
        try (Connection conn = connect(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);            System.out.println("Connecting to database: " + DB_URL);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Problem problem = new Problem();
                problem.id = rs.getInt("id");
                problem.title = rs.getString("title");
                problem.description = rs.getString("description");
                problem.boilerplate = rs.getString("boilerplate");
                return Optional.of(problem);
            }
        } catch (SQLException e) {
            System.err.println("Error getting problem by ID: " + e.getMessage());
        }
        return Optional.empty();
    }
}