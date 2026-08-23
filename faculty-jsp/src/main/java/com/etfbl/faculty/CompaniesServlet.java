package com.etfbl.faculty;

import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;

@WebServlet("/companies")
public class CompaniesServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String search = request.getParameter("search");
            String suffix = search == null || search.isBlank() ? "" : "?search=" + java.net.URLEncoder.encode(search, java.nio.charset.StandardCharsets.UTF_8);
            request.setAttribute("companies", arrayOrEmpty(api.get("/api/companies" + suffix, token(request))));
            request.setAttribute("search", search == null ? "" : search);
            page(request, response, "companies");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/companies");
        } catch (Exception exception) {
            throw new IOException(exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getParameter("action");
        try {
            if ("create".equals(action)) {
                String name = required(request, "name");
                String email = required(request, "email");
                String password = required(request, "password");
                api.post("/api/companies", token(request), java.util.Map.of("name", name, "email", email, "password", password));
                flash(request, "success", "Company account created.");
            } else if ("update".equals(action)) {
                api.put("/api/companies/" + required(request, "id"), token(request),
                        java.util.Map.of("name", required(request, "name")));
                flash(request, "success", "Company details updated.");
            } else if ("active".equals(action)) {
                api.patch("/api/companies/" + required(request, "id") + "/active", token(request),
                        java.util.Map.of("active", Boolean.parseBoolean(request.getParameter("active"))));
                flash(request, "success", "Company account status updated.");
            }
            response.sendRedirect(request.getContextPath() + "/companies");
        } catch (IllegalArgumentException exception) {
            flash(request, "danger", exception.getMessage());
            response.sendRedirect(request.getContextPath() + "/companies");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/companies");
        }
    }

    private String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Complete all required fields.");
        return value.trim();
    }
}
