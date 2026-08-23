package com.etfbl.faculty;

import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Map;

@WebServlet("/students")
@MultipartConfig(maxFileSize = 2 * 1024 * 1024, maxRequestSize = 3 * 1024 * 1024)
public class StudentsServlet extends BaseServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            String search = request.getParameter("search");
            String suffix = search == null || search.isBlank() ? "" : "?search=" + URLEncoder.encode(search, StandardCharsets.UTF_8);
            request.setAttribute("students", arrayOrEmpty(api.get("/api/students" + suffix, token(request))));
            request.setAttribute("search", search == null ? "" : search);
            page(request, response, "students");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/students");
        } catch (Exception exception) {
            throw new IOException(exception);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        String action = request.getParameter("action");
        try {
            if ("create".equals(action)) {
                api.post("/api/students", token(request), Map.of(
                        "firstName", required(request, "firstName"), "lastName", required(request, "lastName"),
                        "email", required(request, "email"), "password", required(request, "password")));
                flash(request, "success", "Student account created.");
            } else if ("update".equals(action)) {
                api.put("/api/students/" + required(request, "id"), token(request), Map.of(
                        "firstName", required(request, "firstName"), "lastName", required(request, "lastName")));
                flash(request, "success", "Student details updated.");
            } else if ("deactivate".equals(action)) {
                api.patch("/api/students/" + required(request, "id") + "/deactivate", token(request), null);
                flash(request, "success", "Student account deactivated.");
            } else if ("import".equals(action)) {
                Part file = request.getPart("file");
                if (file == null || file.getSize() == 0 || !file.getSubmittedFileName().toLowerCase().endsWith(".csv")) {
                    throw new IllegalArgumentException("Choose a non-empty CSV file.");
                }
                var result = api.uploadCsv("/api/import/students", token(request), file.getInputStream().readAllBytes(), file.getSubmittedFileName());
                flash(request, "success", "CSV import finished: " + result.path("created").asInt() + " created, "
                        + result.path("skipped").asInt() + " skipped.");
            }
            response.sendRedirect(request.getContextPath() + "/students");
        } catch (IllegalArgumentException exception) {
            flash(request, "danger", exception.getMessage());
            response.sendRedirect(request.getContextPath() + "/students");
        } catch (ApiClient.ApiException exception) {
            failure(request, response, exception, "/students");
        } catch (Exception exception) {
            flash(request, "danger", "Could not import the file.");
            response.sendRedirect(request.getContextPath() + "/students");
        }
    }

    private String required(HttpServletRequest request, String name) {
        String value = request.getParameter(name);
        if (value == null || value.isBlank()) throw new IllegalArgumentException("Complete all required fields.");
        return value.trim();
    }
}
