package com.etfbl.company;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.util.Map;

@WebServlet("/login")
public class LoginServlet extends BaseServlet {
    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException { if (request.getSession(false) != null && request.getSession(false).getAttribute("accessToken") != null) { response.sendRedirect(request.getContextPath() + "/dashboard"); return; } if (request.getParameter("expired") != null) request.setAttribute("expired", true); try { page(request, response, "login"); } catch (Exception exception) { throw new IOException(exception); } }
    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String email = request.getParameter("email"), password = request.getParameter("password");
        if (email == null || email.isBlank() || password == null || password.isBlank()) { showError(request, response, "Enter your email address and password.", email); return; }
        try {
            JsonNode result = api.post("/api/auth/login", null, Map.of("email", email.trim(), "password", password));
            if (!"COMPANY".equals(result.path("role").asText())) { showError(request, response, "This portal is available only to company accounts.", email); return; }
            long userId = result.path("userId").asLong();
            long companyId = 0;
            for (JsonNode item : api.get("/api/companies", result.path("accessToken").asText())) if (item.path("user").path("id").asLong() == userId) { companyId = item.path("id").asLong(); break; }
            if (companyId == 0) throw new ApiClient.ApiException(403, "No company profile is linked to this account.");
            HttpSession session = request.getSession(true); session.setAttribute("accessToken", result.path("accessToken").asText()); session.setAttribute("userEmail", result.path("email").asText(email)); session.setAttribute("companyId", companyId);
            response.sendRedirect(request.getContextPath() + "/dashboard");
        } catch (ApiClient.ApiException exception) { showError(request, response, exception.getMessage(), email); }
    }
    private void showError(HttpServletRequest request, HttpServletResponse response, String error, String email) throws IOException { request.setAttribute("error", error); request.setAttribute("email", email); try { page(request, response, "login"); } catch (Exception exception) { throw new IOException(exception); } }
}
