package com.etfbl.faculty;

import com.fasterxml.jackson.databind.JsonNode;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public abstract class BaseServlet extends HttpServlet {
    protected ApiClient api;

    @Override
    public void init() throws ServletException {
        String baseUrl = getServletContext().getInitParameter("apiBaseUrl");
        api = new ApiClient(baseUrl == null || baseUrl.isBlank() ? "http://localhost:8080" : baseUrl);
    }

    protected String token(HttpServletRequest request) {
        Object value = request.getSession(false).getAttribute("accessToken");
        return value == null ? null : value.toString();
    }

    protected void page(HttpServletRequest request, HttpServletResponse response, String view)
            throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + view + ".jsp").forward(request, response);
    }

    protected void flash(HttpServletRequest request, String type, String text) {
        request.getSession().setAttribute("flashType", type);
        request.getSession().setAttribute("flashText", text);
    }

    protected void failure(HttpServletRequest request, HttpServletResponse response, ApiClient.ApiException exception,
                           String redirect) throws IOException {
        if (exception.status() == 401 || exception.status() == 403) {
            request.getSession().invalidate();
            response.sendRedirect(request.getContextPath() + "/login?expired=1");
            return;
        }
        flash(request, "danger", exception.getMessage());
        response.sendRedirect(request.getContextPath() + redirect);
    }

    protected List<Map<String, Object>> arrayOrEmpty(JsonNode node) {
        return api.asList(node);
    }
}
