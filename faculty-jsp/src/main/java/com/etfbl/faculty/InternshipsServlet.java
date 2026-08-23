package com.etfbl.faculty;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@WebServlet("/internships")
public class InternshipsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String search = request.getParameter("search");
            String suffix = search == null || search.isBlank() ? "" : "?search=" + URLEncoder.encode(search, StandardCharsets.UTF_8);
            request.setAttribute("internships", arrayOrEmpty(api.get("/api/internships" + suffix, token(request))));
            request.setAttribute("search", search == null ? "" : search);
            page(request, response, "internships");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/internships");
        } catch (Exception exception) {
            throw new IOException(exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String id = request.getParameter("id");
            if (id == null || !id.matches("\\d+")) throw new IllegalArgumentException("Invalid internship.");
            api.patch("/api/internships/" + id + "/deactivate", token(request), null);
            flash(request, "success", "Internship listing deactivated.");
            response.sendRedirect(request.getContextPath() + "/internships");
        } catch (IllegalArgumentException exception) {
            flash(request, "danger", exception.getMessage());
            response.sendRedirect(request.getContextPath() + "/internships");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/internships");
        }
    }
}
