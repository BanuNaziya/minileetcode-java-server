package com.minileetcode;

import com.minileetcode.models.Problem;
import java.util.List;
import java.util.stream.Collectors;

public class HtmlGenerator {

    // Utility to escape HTML to prevent XSS
    private static String escape(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }

    // Generates the Login or Signup Page
    public static String getAuthPage(String pageTitle, String formAction, String linkHref, String linkText, String error) {
        String errorHtml = error == null ? "" : "<p class=\"error\">" + escape(error) + "</p>";
        return "<!DOCTYPE html>"
             + "<html><head><title>" + escape(pageTitle) + "</title><link rel=\"stylesheet\" href=\"/style.css\"></head>"
             + "<body><div class=\"auth-container\">"
             + "<h2>" + escape(pageTitle) + "</h2>"
             + "<form method=\"POST\" action=\"" + formAction + "\">"
             + errorHtml
             + "<label for=\"username\">Username:</label>"
             + "<input type=\"text\" id=\"username\" name=\"username\" required>"
             + "<label for=\"password\">Password:</label>"
             + "<input type=\"password\" id=\"password\" name=\"password\" required>"
             + "<button type=\"submit\">" + escape(pageTitle) + "</button>"
             + "</form>"
             + "<a href=\"" + linkHref + "\">" + escape(linkText) + "</a>"
             + "</div></body></html>";
    }

    // Generates the list of problems
    public static String getProblemListPage(List<Problem> problems, String username) {
        String problemLinks = problems.stream()
            .map(p -> "<li><a href=\"/problem?id=" + p.id + "\">" + escape(p.title) + "</a></li>")
            .collect(Collectors.joining(""));
        return "<!DOCTYPE html>"
             + "<html><head><title>Problems</title><link rel=\"stylesheet\" href=\"/style.css\"></head>"
             + "<body><div class=\"full-container\">"
             + "<header><h1>Mini LeetCode</h1><div class=\"user-info\">Welcome, " + escape(username) + " | <a href=\"/logout\">Logout</a></div></header>"
             + "<main class=\"problem-list-main\"><h2>All Problems</h2><ul>" + problemLinks + "</ul></main>"
             + "</div></body></html>";
    }

    // Generates the split-screen problem view
    public static String getProblemViewPage(Problem problem, String userCode, String result) {
        String code = userCode != null ? userCode : problem.boilerplate;
        String resultHtml = result == null ? "" : "<h3>Result</h3><pre class=\"result-output\">" + escape(result) + "</pre>";
        return "<!DOCTYPE html>"
             + "<html><head><title>" + escape(problem.title) + "</title><link rel=\"stylesheet\" href=\"/style.css\"></head>"
             + "<body><div class=\"split-container\">"
             + "<div class=\"problem-pane\">"
             + "<a href=\"/\" class=\"back-link\">&larr; Back to Problems</a>"
             + "<h1>" + escape(problem.title) + "</h1>"
             + "<p>" + escape(problem.description).replace("\n", "<br>") + "</p>"
             + "</div>"
             + "<div class=\"editor-pane\">"
             + "<form method=\"POST\" action=\"/submit\">"
             + "<input type=\"hidden\" name=\"problemId\" value=\"" + problem.id + "\">"
             + "<textarea name=\"code\" id=\"code-editor\">" + escape(code) + "</textarea>"
             + "<button type=\"submit\">Submit</button>"
             + "</form>"
             + "<div class=\"output-container\">" + resultHtml + "</div>"
             + "</div>"
             + "</div></body></html>";
    }
}