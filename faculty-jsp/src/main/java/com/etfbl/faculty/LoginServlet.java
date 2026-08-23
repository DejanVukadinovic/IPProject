package com.etfbl.faculty;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.Map;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (request.getSession(false) != null && request.getSession(false).getAttribute("accessToken") != null) {
            response.sendRedirect(request.getContextPath() + "/dashboard");
            return;
        }
        if (request.getParameter("expired") != null) request.setAttribute("expired", true);
        try {
            page(request, response, "login");
        } catch (Exception exception) {
            throw new IOException(exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            request.setAttribute("error", "Enter your email address and password.");
            request.setAttribute("email", email);
            try { page(request, response, "login"); } catch (Exception exception) { throw new IOException(exception); }
            return;
        }
        try {
            JsonNode result = api.post("/api/auth/login", null, Map.of("email", email.trim(), "password", password));
            if (!"FACULTY".equals(result.path("role").asText())) {
                request.setAttribute("error", "This portal is available only to faculty accounts.");
                request.setAttribute("email", email);
                try { page(request, response, "login"); } catch (Exception exception) { throw new IOException(exception); }
                return;
            }
            HttpSession session = request.getSession(true);
            session.setAttribute("accessToken", result.path("accessToken").asText());
            session.setAttribute("userEmail", result.path("email").asText(email));
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (ApiClient.ApiException exception) {
            request.setAttribute("error", exception.getMessage());
            request.setAttribute("email", email);
            try { page(request, response, "login"); } catch (Exception nested) { throw new IOException(nested); }
        }
    }
}
